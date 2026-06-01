package llvm.optimization;

import llvm.BBlock;
import llvm.instruction.*;
import llvm.operand.LiteralOperand;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

import java.util.*;

public class SSCP {
    public static void run(List<BBlock> blocks) {
        InstUtil util = new InstUtil();
        UseDef check = new UseDef();
        check.rebuild(blocks);

        Map<RegisterOperand, SimpleValue> valMap = new HashMap<>(); //Need this for finding const values in the func
        Queue<Instruction> worklist = new ArrayDeque<>();

        //First loop (over each SSA register)
        for(BBlock block : blocks) {
            for(Instruction inst : block.getBody()) {
                RegisterOperand def = util.defReg(inst);

                if (def != null) {
                    valMap.put(def, SimpleValue.bot());
                    worklist.add(inst);
                }
            }
        }

        //Second loop
        while(!(worklist.isEmpty())) {
            Instruction inst = worklist.remove();
            RegisterOperand def = util.defReg(inst);

            if (def == null)
                continue;

            SimpleValue oldVal = valMap.getOrDefault(def, SimpleValue.top());
            SimpleValue newVal = evalInst(inst, valMap);

            //If the value changed, then the users should be changed
            if (!newVal.equals(oldVal)) {
                valMap.put(def, newVal);

                for (Instruction user : def.getUsages()) {
                    worklist.add(user);
                }
            }
        }

        rewriteUses(blocks, valMap);
        check.rebuild(blocks);
    }

    private static SimpleValue evalInst(Instruction inst, Map<RegisterOperand, SimpleValue> valMap) {
        if (inst instanceof BinaryInstruction binary)
            return evalBinary(binary, valMap);

        if (inst instanceof PhiInstruction phi)
            return evalPhi(phi, valMap);

        if (inst instanceof TernaryInstruction ternary)
            return evalTernary(ternary, valMap);

        return SimpleValue.top();
    }

    private static SimpleValue getValue(Operand op, Map<RegisterOperand, SimpleValue> valMap) {
        if (op instanceof LiteralOperand lit)
            return SimpleValue.constant(lit.value);

        if (op instanceof RegisterOperand reg) {
            Operand resolved = reg.resolve();

            if (resolved instanceof LiteralOperand lit)
                return SimpleValue.constant(lit.value);

            if (resolved instanceof RegisterOperand resolvedReg)
                return valMap.getOrDefault(resolvedReg, SimpleValue.top());
        }

        return SimpleValue.top();
    }

    private static SimpleValue evalBinary(BinaryInstruction inst, Map<RegisterOperand, SimpleValue> valMap) {
        SimpleValue left = getValue(inst.left, valMap);
        SimpleValue right = getValue(inst.right, valMap);

        //Check if either side is top
        if (left.t == SimpleValue.Type.TOP || right.t == SimpleValue.Type.TOP) {
            return SimpleValue.top();
        }

        //Check if either side is bot
        if (left.t == SimpleValue.Type.BOT || right.t == SimpleValue.Type.BOT) {
            return SimpleValue.bot();
        }

        int l = left.value;
        int r = right.value;

        //Go through each possible bop to simplify the constant
        //Note: Have to check div by 0
        return switch (inst.op) {
            case ADD -> SimpleValue.constant(l + r);
            case SUB -> SimpleValue.constant(l - r);
            case MUL -> SimpleValue.constant(l * r);
            case SDIV -> r == 0 ? SimpleValue.top() : SimpleValue.constant(l / r);
            case AND -> SimpleValue.constant(l & r);
            case OR -> SimpleValue.constant(l | r);
            case XOR -> SimpleValue.constant(l ^ r);
            case EQ -> SimpleValue.constant(l == r ? 1 : 0);
            case NE -> SimpleValue.constant(l != r ? 1 : 0);
            case SLT -> SimpleValue.constant(l < r ? 1 : 0);
            case SLE -> SimpleValue.constant(l <= r ? 1 : 0);
            case SGT -> SimpleValue.constant(l > r ? 1 : 0);
            case SGE -> SimpleValue.constant(l >= r ? 1 : 0);
        };
    }

    private static void rewriteUses(List<BBlock> blocks, Map<RegisterOperand, SimpleValue> valMap) {
        //Go through each instruction and try to rewrite it
        for (BBlock block : blocks) {
            for (Instruction inst : block.getBody()) {
                switch (inst) {
                    case BinaryInstruction binary -> {
                        binary.left = replaceIfConst(binary.left, valMap);
                        binary.right = replaceIfConst(binary.right, valMap);
                    }
                    case TernaryInstruction ternary ->
                            ternary.val = replaceIfConst(ternary.val, valMap);
                    case gepInstruction gep ->
                            gep.value = replaceIfConst(gep.value, valMap);
                    case storeInstruction store ->
                            store.left = replaceIfConst(store.left, valMap);
                    case callInstruction call -> {
                        for (int i = 0; i < call.args.size(); i++) {
                            call.args.set(i, replaceIfConst(call.args.get(i), valMap));
                        }
                    }
                    case RetInstruction ret ->
                            ret.val = replaceIfConst(ret.val, valMap);
                    case CondBrInstruction branch ->
                            branch.cond = replaceIfConst(branch.cond, valMap);
                    case PhiInstruction phi ->
                            rewritePhi(phi, valMap);
                    default -> {
                        //Do nothing
                    }
                }
            }
        }
    }

    //If the value is const (not bot or top), then replace it with a const, otherwise return the original
    private static Operand replaceIfConst(Operand op, Map<RegisterOperand, SimpleValue> valMap) {
        if (!(op instanceof RegisterOperand reg)) {
            return op;
        }

        Operand resolved = reg.resolve();
        if (resolved instanceof LiteralOperand) {
            return resolved;
        }

        if (!(resolved instanceof RegisterOperand resolvedReg)) {
            return op;
        }

        SimpleValue val = valMap.get(resolvedReg);

        //Check if the val is const
        if (val == null || !val.isConst()) {
            return op;
        }

        //Make a constant for the operation to use
        LiteralOperand lit = new LiteralOperand();
        lit.value = val.value;
        lit.t = resolvedReg.getType();

        return lit;
    }

    //This for the special case of phi instructions
    private static void rewritePhi(PhiInstruction phi, Map<RegisterOperand, SimpleValue> valMap) {
        //Replace phi incoming vals when the source reg is const
        for (int i = 0; i < phi.getPairs().size(); i++) {
            Operand oldValue = phi.getPairs().get(i).first();
            Operand newValue = replaceIfConst(oldValue, valMap);

            if (newValue != oldValue) {
                phi.replacePairValue(i, newValue);
            }
        }
    }

    private static SimpleValue evalPhi(PhiInstruction phi, Map<RegisterOperand, SimpleValue> valMap) {
        SimpleValue res = SimpleValue.bot();

        for(Pair<Operand, String> pair : phi.getPairs())
            res = res.join(getValue(pair.first(), valMap));

        return res;
    }

    private static SimpleValue evalTernary(TernaryInstruction inst, Map<RegisterOperand, SimpleValue> valMap) {
        SimpleValue val = getValue(inst.val, valMap);
        SimpleValue ans = SimpleValue.top();

        if (val.t == SimpleValue.Type.TOP) {
            return SimpleValue.top();
        }

        if (val.t == SimpleValue.Type.BOT) {
            return SimpleValue.bot();
        }

        switch (inst.op) {
            case ZEXT -> ans = SimpleValue.constant(val.value);
            case TRUNC -> ans = SimpleValue.constant(truncateToTarget(val.value, inst.right));
            case BITCAST -> ans = SimpleValue.top();
        };

        return ans;
    }

    private static int truncateToTarget(int value, llvm.type.Type target) {
        if ("i1".equals(target.toString())) {
            return value & 1;
        }

        return value;
    }
}

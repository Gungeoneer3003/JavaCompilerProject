package llvm.optimization;

import llvm.instruction.*;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

import java.util.ArrayList;
import java.util.List;



//This is a class that will pull the useful info I need from an inst
//It's kinda like a visitor but not quite
public class InstUtil {
    public RegisterOperand defReg(Instruction inst) {
        RegisterOperand ans;

        //Check out all of the instructions that
        switch (inst) {
            case BinaryInstruction i -> ans = i.res;
            case PhiInstruction i -> ans = i.res;
            case TernaryInstruction i -> ans = i.res;
            case gepInstruction i -> ans = i.res;
            case loadInstruction i -> ans = i.res;
            case AllocaInstruction i -> ans = i.res;
            case callInstruction i -> ans = i.res;
            default -> ans = null;
        }
        ;

        return ans;
    }

    public List<Operand> usedOps(Instruction inst) {
        List<Operand> ans;

        switch (inst) {
            case BinaryInstruction i -> ans = list(i.left, i.right);
            case TernaryInstruction i -> ans = list(i.val);
            case gepInstruction i -> ans = list(i.value);
            case loadInstruction i -> ans = list(i.op);
            case storeInstruction i -> ans = list(i.left, i.right);
            case callInstruction i -> ans = new ArrayList<>(i.args);
            case RetInstruction i -> ans = list(i.val);
            case CondBrInstruction i -> ans = list(i.cond);
            case PhiInstruction i -> ans = phiOperands(i);
            default -> ans = List.of();
        }
        ;

        return ans;
    }

    //Go through each operand and return it as a list
    private List<Operand> list(Operand... operands) {
        List<Operand> ans = new ArrayList<>();

        for (Operand operand : operands) {
            if (operand != null) {
                ans.add(operand);
            }
        }

        return ans;
    }

    //This should be a special case since there could be a ton of operands to a single phi inst
    private List<Operand> phiOperands(PhiInstruction phi) {
        List<Operand> ans = new ArrayList<>();

        for (Pair<Operand, String> pair : phi.getPairs()) {
            ans.add(pair.first());
        }

        return ans;
    }
}

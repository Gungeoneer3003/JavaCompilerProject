package arm;

import llvm.BBlock;
import llvm.instruction.CondBrInstruction;
import llvm.instruction.Instruction;
import llvm.instruction.Pair;
import llvm.instruction.PhiInstruction;
import llvm.instruction.RetInstruction;
import llvm.instruction.VoidRetInstruction;
import llvm.instruction.brInstruction;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//Lowers phi instructions into explicit copies before ARM generation
public class LeaveSSA {
    public static void run(List<BBlock> blocks) {
        Map<String, BBlock> byLabel = blockMap(blocks);

        for (BBlock block : blocks)
            lowerBlock(block, byLabel);
    }

    private static void lowerBlock(BBlock block, Map<String, BBlock> byLabel) {
        List<Instruction> body = block.getBody();
        List<PhiInstruction> phis = new ArrayList<>();

        for (Instruction instruction : body) {
            if (instruction instanceof PhiInstruction phi)
                phis.add(phi);
        }

        for (PhiInstruction phi : phis)
            lowerPhi(block, phi, byLabel);
    }

    private static void lowerPhi(BBlock block, PhiInstruction phi, Map<String, BBlock> byLabel) {
        RegisterOperand temp = new RegisterOperand();
        temp.name = phi.res.name + "_phi";
        temp.t = phi.t;

        for (Pair<Operand, String> pair : phi.getPairs()) {
            BBlock pred = byLabel.get(pair.second());

            if (pred == null)
                throw new IllegalStateException("missing phi predecessor " + pair.second());

            insertBeforeTerminator(pred, new ArmCopyInstr(temp, pair.first()));
        }

        replace(block, phi, new ArmCopyInstr(phi.res, temp));
    }

    private static void insertBeforeTerminator(BBlock block, Instruction instruction) {
        List<Instruction> body = block.getBody();
        int index = body.size();

        if (!body.isEmpty() && isTerminator(body.getLast()))
            index--;

        body.add(index, instruction);
    }

    private static void replace(BBlock block, Instruction oldInstruction, Instruction newInstruction) {
        List<Instruction> body = block.getBody();
        int index = body.indexOf(oldInstruction);

        if (index < 0)
            throw new IllegalStateException("phi not found in block " + block.naming());

        body.set(index, newInstruction);
    }

    private static boolean isTerminator(Instruction instruction) {
        return instruction instanceof RetInstruction
                || instruction instanceof VoidRetInstruction
                || instruction instanceof brInstruction
                || instruction instanceof CondBrInstruction;
    }

    private static Map<String, BBlock> blockMap(List<BBlock> blocks) {
        Map<String, BBlock> result = new HashMap<>();

        for (BBlock block : blocks)
            result.put(block.naming(), block);

        return result;
    }
}

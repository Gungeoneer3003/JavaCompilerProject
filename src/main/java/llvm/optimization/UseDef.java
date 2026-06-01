package llvm.optimization;

import llvm.BBlock;
import llvm.instruction.Instruction;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

//This class helps for finding definitions and usages
public class UseDef {
    //This will essentially go through the whole list, find instructions with
    //register operands and rebuild them.
    public void rebuild(List<BBlock> blocks) {
        InstUtil util = new InstUtil();
        Set<RegisterOperand> regs = new HashSet<>();

        //Go through each instruction in the CFG
        //Look for instructions that have to be cleared
        for (BBlock block : blocks) {
            for(Instruction inst : block.getBody()) {
                //Is this an inst that has a res?
                RegisterOperand def = util.defReg(inst);
                if (def != null) {
                    regs.add(def);
                }

                //Is this an inst that use ops?
                for (Operand op : util.usedOps(inst)) {
                    RegisterOperand reg = usedRegister(op);
                    if (reg != null) {
                        regs.add(reg);
                    }
                }
            }
        }

        //Now clear out all the ones that are used
        for (RegisterOperand r : regs)
            r.clearOut();

        //Now go through each instruction again in the cfg
        //This time set the definition if res is present
        for (BBlock block : blocks) {
            for(Instruction inst : block.getBody()) {
                //Is this an inst that has a res?
                RegisterOperand def = util.defReg(inst);
                if (def != null) {
                    def.setDef(inst);
                }

                //Is this an inst that use ops?
                for (Operand op : util.usedOps(inst)) {
                    RegisterOperand reg = usedRegister(op);
                    if (reg != null) {
                        reg.addUsage(inst);
                    }
                }
            }
        }


    }

    private RegisterOperand usedRegister(Operand op) {
        if (op instanceof RegisterOperand reg) {
            return reg.resolveRegister();
        }

        return null;
    }

}

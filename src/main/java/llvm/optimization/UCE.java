package llvm.optimization;

import llvm.BBlock;
import llvm.instruction.Instruction;
import llvm.operand.RegisterOperand;

import java.util.Iterator;
import java.util.List;

//This class represents running Useless Code Elimination
public class UCE {
    public static void run(List<BBlock> blocks) {
        InstUtil util = new InstUtil();
        UseDef check = new UseDef();
        boolean flag = true;

        while(flag) {
            //Assume there's no more removals until it's found there's another
            flag = false;
            check.rebuild(blocks);

            for (BBlock block : blocks) {
                //Use an iterator for instructions since they have to be removed
                Iterator<Instruction> iter = block.getBody().iterator();

                while(iter.hasNext()) {
                    Instruction inst = iter.next();
                    RegisterOperand def = util.defReg(inst);

                    //Check that the def exists, usages is empty, and is safe to remove
                    if (def != null
                            && def.getUsages().isEmpty()
                            && inst.isPure()) {
                        iter.remove();
                        flag = true; //There could be more to remove
                    }
                }
            }
        }

    }
}

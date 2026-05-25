package llvm.instruction;

import llvm.BBlock;

public class brInstruction
extends AbstractInstruction {
    public BBlock dest;

    @Override
    public String toString() {
        //Unconditional jump to another block
        return "br label %" + this.dest.naming();
    }
}

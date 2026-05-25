package llvm.instruction;

import llvm.BBlock;
import llvm.operand.Operand;

public class CondBrInstruction
extends AbstractInstruction {
    public Operand cond;
    public BBlock iftrue;
    public BBlock iffalse;

    @Override
    public String toString() {
        //Branch based on an i1 condition
        return "br i1 " + this.cond + ", label %" + this.iftrue.naming()
                + ", label %" + this.iffalse.naming();
    }
}

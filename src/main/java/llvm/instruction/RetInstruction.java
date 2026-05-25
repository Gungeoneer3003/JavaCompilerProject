package llvm.instruction;

import llvm.operand.Operand;
import llvm.type.Type;

public class RetInstruction
extends AbstractInstruction {
    public Type t;
    public Operand val;

    @Override
    public String toString() {
        //Return a typed value
        return "ret " + this.t + " " + this.val;
    }
}

package llvm.instruction;

import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.PtrType;
import llvm.type.Type;

public class loadInstruction
extends AbstractInstruction {
    public RegisterOperand res;
    public PtrType t;
    public RegisterOperand op;

    @Override
    public boolean isPure() {
        return true;
    }

    @Override
    public String toString() {
        //Load the base value from a pointer slot
        return this.res + " = load " + this.t.getBase() + ", " + this.t + " " + this.op;
    }
}

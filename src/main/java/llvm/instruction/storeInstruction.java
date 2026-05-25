package llvm.instruction;

import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.PtrType;
import llvm.type.Type;

public class storeInstruction
extends AbstractInstruction {
    public Type leftType;
    public Operand left;
    public PtrType rightType;
    public RegisterOperand right;

    @Override
    public String toString() {
        //Store a value into its pointer slot
        return "store " + this.leftType + " " + this.left + ", " + this.rightType + " " + this.right;
    }
}

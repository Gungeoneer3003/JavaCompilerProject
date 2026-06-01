package llvm.instruction;

//gep stands for GetElementPtr

import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.PtrType;
import llvm.type.StructType;

public class gepInstruction
extends AbstractInstruction {
    public RegisterOperand res;
    public StructType st;
    public Operand value;
    public int index;
    public PtrType resultType;

    @Override
    public boolean isPure() {
        return true;
    }

    @Override
    public String toString() {
        //Compute a field address inside a struct pointer
        return this.res + " = getelementptr " + this.st + ", " + this.st + "* "
                + this.value + ", i32 0, i32 " + this.index;
    }
}

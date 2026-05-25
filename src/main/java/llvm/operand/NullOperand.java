package llvm.operand;

public class NullOperand
extends AbstractOperand {
    @Override
    public String toString() {
        //LLVM prints null pointers as null
        return "null";
    }
}

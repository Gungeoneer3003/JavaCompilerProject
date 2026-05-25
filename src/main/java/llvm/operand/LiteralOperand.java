package llvm.operand;

public class LiteralOperand
extends AbstractOperand {
    public int value;

    @Override
    public String toString() {
        //Print the raw integer value
        return Integer.toString(this.value);
    }
}

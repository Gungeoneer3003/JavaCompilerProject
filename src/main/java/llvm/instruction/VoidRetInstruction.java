package llvm.instruction;

public class VoidRetInstruction
extends AbstractInstruction {
    @Override
    public String toString() {
        //Return from a void function
        return "ret void";
    }
}

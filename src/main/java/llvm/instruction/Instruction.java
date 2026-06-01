package llvm.instruction;

public interface Instruction {
    default boolean isPure() {
        return false;
    }
}

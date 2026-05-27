package llvm.instruction;

public record Pair<T, U>(T first, U second) {
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("[");
        sb.append(first);
        sb.append(", %");
        sb.append(second);
        sb.append("]");

        return sb.toString();
    }
}

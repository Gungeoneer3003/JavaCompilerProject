package llvm.type;

public class NullType
extends AbstractType {
    @Override
    public String toString() {
        //Used only as a placeholder before a real pointer type is known
        return "ptr";
    }
}

package llvm.type;

public class PtrType
extends AbstractType {
    private Type t;

    public PtrType(Type t) {
        this.t = t;
    }

    public Type getBase() {
        //Return the type this pointer points at
        return this.t;
    }

    @Override
    public String toString() {
        return this.t.toString() + "*";
    }
}

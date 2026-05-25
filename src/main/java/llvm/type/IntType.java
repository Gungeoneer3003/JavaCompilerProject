package llvm.type;

public class IntType
extends AbstractType {
    int i;

    public IntType(int x) {
        this.i = x; //at the moment, all registers are i64
    }

    @Override
    public String toString() {
        //LLVM integer types are printed like i64 or i1
        return "i" + this.i;
    }
}

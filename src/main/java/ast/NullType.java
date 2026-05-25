package ast;

//This is a new type
//Based off of IntType

public class NullType
    implements Type
{
    @Override
    public llvm.type.Type translate() {
        return new llvm.type.NullType();
    }
}

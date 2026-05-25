package ast;

public class IntType
   implements Type
{

    @Override
    public llvm.type.Type translate() {
        return new llvm.type.IntType(64); //atm, only 64
    }
}

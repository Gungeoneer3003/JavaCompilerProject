package ast;

public class VoidType
   implements Type
{
    @Override
    public llvm.type.Type translate() {
        return null;
    }
}

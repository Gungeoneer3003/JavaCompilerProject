package ast;

import llvm.type.IntType;

public class BoolType
   implements Type
{
    @Override
    public llvm.type.Type translate() {
        return new IntType(64); //same as int
    }
}

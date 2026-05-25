package ast;

import llvm.BBlock;
import llvm.operand.RegisterOperand;

public interface Lvalue
{
    String naming();
    Type typing(Tristate ts);
    RegisterOperand address(BBlock cur);
}

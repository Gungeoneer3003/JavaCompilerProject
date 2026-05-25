package ast;

import llvm.BBlock;
import llvm.operand.Operand;

public interface Expression
{
    Type typing(Tristate ts);
    Operand translate(BBlock cur);
}

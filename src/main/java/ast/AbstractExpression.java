package ast;

import llvm.BBlock;
import llvm.operand.Operand;

public abstract class AbstractExpression
   implements Expression
{
   private final int lineNum;

   public AbstractExpression(int lineNum)
   {
      this.lineNum = lineNum;
   }

   @Override
   public Operand translate(BBlock cur) {
      //Each real expression should say how it makes its LLVM operand
      throw new UnsupportedOperationException("Missing translate");
   }
}

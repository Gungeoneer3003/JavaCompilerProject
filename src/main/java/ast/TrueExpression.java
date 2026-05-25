package ast;

import llvm.BBlock;
import llvm.operand.LiteralOperand;
import llvm.operand.Operand;

public class TrueExpression
   extends AbstractExpression
{
   public TrueExpression(int lineNum)
   {
      super(lineNum);
   }

   public Type typing(Tristate ts) {
      return new BoolType();
   }

   public Operand translate(BBlock cur) {
      //True is represented as 1
      LiteralOperand literal = new LiteralOperand();
      literal.value = 1;
      literal.t = new llvm.type.IntType(64);
      return literal;
   }
}

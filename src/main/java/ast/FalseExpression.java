package ast;

import llvm.BBlock;
import llvm.operand.LiteralOperand;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

public class FalseExpression
   extends AbstractExpression
{
   public FalseExpression(int lineNum)
   {
      super(lineNum);
   }

   public Type typing(Tristate ts) {
      return new BoolType();
   }

   public Operand translate(BBlock cur) {
      //False is represented as 0
      LiteralOperand literal = new LiteralOperand();
      literal.value = 0;
      literal.t = new llvm.type.IntType(64);
      return literal;
   }
}

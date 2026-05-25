package ast;

import llvm.BBlock;
import llvm.operand.LiteralOperand;
import llvm.operand.Operand;

public class IntegerExpression
   extends AbstractExpression
{
   private final String value;

   public IntegerExpression(int lineNum, String value)
   {
      super(lineNum);
      this.value = value;
   }

   public Type typing(Tristate ts) {
      return new IntType();
   }

   @Override
   public Operand translate(BBlock cur) {
      //Integer literals become i64 constants
      LiteralOperand lit = new LiteralOperand();
      lit.value = Integer.parseInt(this.value);
      lit.t = new llvm.type.IntType(64);

      return lit;
   }
}

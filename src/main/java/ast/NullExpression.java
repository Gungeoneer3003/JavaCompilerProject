package ast;

import llvm.BBlock;
import llvm.operand.NullOperand;
import llvm.operand.Operand;

public class NullExpression
   extends AbstractExpression
{
   public NullExpression(int lineNum)
   {
      super(lineNum);
   }

   public Type typing(Tristate ts) {
      return new NullType();
   }

   @Override
   public Operand translate(BBlock cur) {
      //Null gets its exact pointer type later when context is known
      NullOperand nul = new NullOperand();
      nul.t = new llvm.type.NullType();
      return nul;
   }
}

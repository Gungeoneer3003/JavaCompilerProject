package ast;

import llvm.BBlock;
import llvm.instruction.callInstruction;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

public class ReadExpression
   extends AbstractExpression
{
   public ReadExpression(int lineNum)
   {
      super(lineNum);
   }

   public Type typing(Tristate ts) {
      return new IntType();
   }

   @Override
   public Operand translate(BBlock cur) {
      //Call the runtime reader and keep the result
      llvm.type.Type t = new llvm.type.IntType(64);
      RegisterOperand res = new RegisterOperand();
      res.t = t;
      cur.addBody(callInstruction.valueCall(res, t, "readInt"));
      return res;
   }
}

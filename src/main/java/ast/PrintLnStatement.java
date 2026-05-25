package ast;

import llvm.BBlock;
import llvm.instruction.callInstruction;
import llvm.operand.Operand;

public class PrintLnStatement
   extends AbstractStatement
{
   private final Expression expression;

   public PrintLnStatement(int lineNum, Expression expression)
   {
      super(lineNum);
      this.expression = expression;
   }

   public void check(Tristate ts, Ret r) {
      Type t = this.expression.typing(ts);

      if(!(t instanceof IntType)) {
         System.out.println("Printing requires an int");
         System.exit(1);
      }
   }

   public BBlock translate(BBlock cur) {
      Operand value = this.expression.translate(cur);
      cur.addBody(callInstruction.voidCall("printlnInt", value));

      //Don't need to change cur to another block
      return cur;
   }
}

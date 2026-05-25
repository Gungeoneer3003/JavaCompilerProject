package ast;

import llvm.BBlock;
import llvm.instruction.callInstruction;

import java.util.List;

public class InvocationStatement
   extends AbstractStatement
{
   private final Expression expression;

   public InvocationStatement(int lineNum, Expression expression)
   {
      super(lineNum);
      this.expression = expression;
   }

   public void check(Tristate ts, Ret r) {
      //Immediately check the expression type
      if(!(this.expression instanceof InvocationExpression)) {
         System.out.println("Cannot invoke this expression");
         System.exit(1);
      }

      //Then check the expression internally
      Type t = this.expression.typing(ts);
   }

   public BBlock translate(BBlock cur) {
      ((InvocationExpression)this.expression).emit(cur, false);
      return cur;
   }
}

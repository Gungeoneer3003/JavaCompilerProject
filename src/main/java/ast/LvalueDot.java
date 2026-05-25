package ast;

import llvm.BBlock;
import llvm.operand.RegisterOperand;

public class LvalueDot
   implements Lvalue
{
   private final int lineNum;
   private final Expression left;
   private final String id;

   public LvalueDot(int lineNum, Expression left, String id)
   {
      this.lineNum = lineNum;
      this.left = left;
      this.id = id;
   }

   public String naming() {
      return this.id;
   }

   public Type typing(Tristate ts) {
      Type t = this.left.typing(ts);

      if (t instanceof StructType st) {
         if (ts.st().containsKey(st.naming())) {
            return ts.st().get(st.naming()).get(this.id);
         }
      }

      System.out.println("Bad dot");
      System.exit(1);

      return new NullType();
   }

   @Override
   public RegisterOperand address(BBlock cur) {
      //Use the same field address helper as dot expressions
      return DotExpression.fieldAddress(this.left, this.id, cur);
   }
}

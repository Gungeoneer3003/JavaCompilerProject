package ast;

import llvm.BBlock;
import llvm.instruction.VoidRetInstruction;

public class ReturnEmptyStatement
   extends AbstractStatement
{
   public ReturnEmptyStatement(int lineNum)
   {
      super(lineNum);
   }

   public void check(Tristate ts, Ret r) {
      Type rT = ts.s().search("_retType");

      if(!(rT instanceof VoidType)) {
         System.out.println("Expected a non-empty return");
      }

      r.flag = true;
   }

   public BBlock translate(BBlock cur) {
      VoidRetInstruction r = new VoidRetInstruction();
      cur.addBody(r);
      return cur;
   }
}

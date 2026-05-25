package ast;

import llvm.BBlock;
import llvm.operand.RegisterOperand;

public class LvalueId
   implements Lvalue
{
   private final int lineNum;
   private final String id;

   public LvalueId(int lineNum, String id)
   {
      this.lineNum = lineNum;
      this.id = id;
   }

   public String naming() {
      return this.id;
   }

   public Type typing(Tristate ts) {
      if(ts.s().present(this.id)) {
         return ts.s().search(this.id);
      }
      else {
         System.out.println("Unknown lvalue");
         System.exit(1);
         return new NullType();
      }
   }

   @Override
   public RegisterOperand address(BBlock cur) {
      //Assignments need the slot address, not the loaded value
      RegisterOperand slot = cur.tc.ss.get(this.id);
      if (slot == null) {
         throw new IllegalStateException("Missing slot");
      }

      return slot;
   }
}

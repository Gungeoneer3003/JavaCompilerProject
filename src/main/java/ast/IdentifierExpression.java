package ast;

import llvm.BBlock;
import llvm.instruction.loadInstruction;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.PtrType;

import static java.lang.System.exit;

public class IdentifierExpression
   extends AbstractExpression
{
   private final String id;

   public IdentifierExpression(int lineNum, String id)
   {
      super(lineNum);
      this.id = id;
   }

   public String naming() {
      return this.id;
   }

   public Type typing(Tristate ts) {
      if (ts.s().present(this.id))
         return ts.s().search(this.id);
      else {
         System.out.println("Unknown variable");
         exit(1);
      }

      //It shouldn't get here
      return new NullType();
   }

   @Override
   public Operand translate(BBlock cur) {
      if(cur.tc.ur
              && cur.tc.regVars.contains(this.id))
      {
         Operand val = cur.readVar(this.id);

         //The identifier should not be null
         if(val == null)
            throw new IllegalStateException("This variable is uninitialized: " + this.id);

         return val;
      }
      else {
         //Find the stack/global slot for the identifier
         RegisterOperand slot = cur.tc.ss.get(this.id);
         if (slot == null) {
            throw new IllegalStateException("Missing slot");
         }

         //Load from the slot and return the actual value
         PtrType slotType = (PtrType) slot.getType();
         RegisterOperand res = new RegisterOperand();
         res.t = slotType.getBase();

         loadInstruction load = new loadInstruction();
         load.res = res;
         load.t = slotType;
         load.op = slot;
         cur.addBody(load);

         return res;
      }
   }
}

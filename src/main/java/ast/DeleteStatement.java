package ast;

import llvm.BBlock;
import llvm.instruction.InstrTag;
import llvm.instruction.TernaryInstruction;
import llvm.instruction.callInstruction;
import llvm.operand.NullOperand;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.IntType;
import llvm.type.PtrType;

public class DeleteStatement
   extends AbstractStatement
{
   private final Expression expression;

   public DeleteStatement(int lineNum, Expression expression)
   {
      super(lineNum);
      this.expression = expression;
   }

   public void check(Tristate ts, Ret r) {
      Type t = this.expression.typing(ts);

      //Deleting null is questionable, ask about it later
      if(!(t instanceof StructType || t instanceof NullType)) {
         System.out.println("Bad delete");
         System.exit(1);
      }
   }

   public BBlock translate(BBlock cur) {
      PtrType i8ptr = new PtrType(new IntType(8));
      Operand obj = this.expression.translate(cur);

      //Null can be passed to free directly once it has i8* type
      if (obj instanceof NullOperand) {
         ((NullOperand)obj).t = i8ptr;
         cur.addBody(callInstruction.voidCall("free", obj));
         return cur;
      }

      //Free expects i8*, so bitcast structs back to raw pointers
      RegisterOperand raw = new RegisterOperand();
      raw.t = i8ptr;

      TernaryInstruction bitcast = new TernaryInstruction();
      bitcast.res = raw;
      bitcast.op = InstrTag.BITCAST;
      bitcast.left = obj.getType();
      bitcast.val = obj;
      bitcast.right = i8ptr;
      cur.addBody(bitcast);

      cur.addBody(callInstruction.voidCall("free", raw));
      return cur;
   }
}

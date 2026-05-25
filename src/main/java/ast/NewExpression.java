package ast;

import llvm.BBlock;
import llvm.instruction.InstrTag;
import llvm.instruction.TernaryInstruction;
import llvm.instruction.callInstruction;
import llvm.operand.LiteralOperand;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.IntType;
import llvm.type.PtrType;

public class NewExpression
   extends AbstractExpression
{
   private final String id;

   public NewExpression(int lineNum, String id)
   {
      super(lineNum);
      this.id = id;
   }

   public String naming() {
      return this.id;
   }

   public Type typing(Tristate ts) {
      if(ts.st().containsKey(this.id))
         return new StructType(-1, this.id); //lineNum doesn't matter much
      else {
         System.out.println("There's no struct of name " + this.id);
         System.exit(1);
      }

      return new NullType();
   }

   @Override
   public Operand translate(BBlock cur) {
      //Find the LLVM struct layout
      llvm.type.StructType st = cur.tc.lst.get(this.id);
      if (st == null) {
         throw new IllegalStateException("Unknown struct");
      }

      //Malloc returns i8*, so start with the raw pointer
      PtrType i8ptr = new PtrType(new IntType(8));
      RegisterOperand raw = new RegisterOperand();
      raw.t = i8ptr;

      //Use the number of fields to compute the allocation size
      LiteralOperand size = new LiteralOperand();
      size.value = st.members.size() * 8;
      size.t = new IntType(64);
      cur.addBody(callInstruction.valueCall(raw, i8ptr, "malloc", size));

      //Bitcast the raw pointer into the struct pointer type
      PtrType structPtr = new PtrType(st);
      RegisterOperand cast = new RegisterOperand();
      cast.t = structPtr;

      TernaryInstruction bitcast = new TernaryInstruction();
      bitcast.res = cast;
      bitcast.op = InstrTag.BITCAST;
      bitcast.left = i8ptr;
      bitcast.val = raw;
      bitcast.right = structPtr;
      cur.addBody(bitcast);

      return cast;
   }
}

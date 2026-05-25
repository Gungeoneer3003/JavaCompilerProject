package ast;

import llvm.BBlock;
import llvm.instruction.InstrTag;
import llvm.instruction.RetInstruction;
import llvm.instruction.TernaryInstruction;
import llvm.operand.NullOperand;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

public class ReturnStatement
   extends AbstractStatement
{
   private final Expression expression;

   public ReturnStatement(int lineNum, Expression expression)
   {
      super(lineNum);
      this.expression = expression;
   }

   public void check(Tristate ts, Ret r) {
      //Immediately check if it should've been void
      Type rT = ts.s().search("_retType");
      if(rT instanceof VoidType) {
         System.out.println("Expected a non-empty return");
         System.exit(1);
      }

      Type t = this.expression.typing(ts);

      if(t.getClass() != rT.getClass()) {
         if(rT instanceof StructType) {
            if(t instanceof NullType) {
               r.flag = true;
               return; //Well that's okay
            }
         }

         System.out.println("Return type does not match expression type");
         System.exit(1);
      }
      else {
         if(t instanceof StructType TS && rT instanceof StructType RS) {
            if(!(TS.naming().equals(RS.naming()))) {
               System.out.println("Struct return type must match");
               System.exit(1);
            }
         }

         //All good
      }

      r.flag = true;
   }

   public BBlock translate(BBlock cur) {
      Operand val = this.expression.translate(cur);
      llvm.type.Type rt = cur.tc.rt.translate();
      val = this.coerce(val, rt, cur);

      RetInstruction ret = new RetInstruction();
      ret.t = rt;
      ret.val = val;
      cur.addBody(ret);

      return cur;
   }

   //This is copied over from AssignmentStatement
   private Operand coerce(Operand value, llvm.type.Type target, BBlock cur) {
      //Check null.
      if (value instanceof NullOperand) {
         ((NullOperand)value).t = target;
         return value;
      }

      //Are they already the right type
      if (value.getType().toString().equals(target.toString())) {
         return value;
      }

      //The boolean and int case
      if ("i1".equals(value.getType().toString()) && "i64".equals(target.toString())) {
         RegisterOperand res = new RegisterOperand();
         res.t = target;

         //Zero extension for the boolean
         TernaryInstruction zext = new TernaryInstruction();
         zext.res = res;
         zext.op = InstrTag.ZEXT;
         zext.left = value.getType();
         zext.val = value;
         zext.right = target;
         cur.addBody(zext);

         return res;
      }

      return value;
   }
}

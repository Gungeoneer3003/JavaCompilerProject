package ast;

import llvm.BBlock;
import llvm.instruction.InstrTag;
import llvm.instruction.TernaryInstruction;
import llvm.instruction.callInstruction;
import llvm.operand.NullOperand;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

import java.util.ArrayList;
import java.util.List;

public class InvocationExpression
   extends AbstractExpression
{
   private final String name;
   private final List<Expression> arguments;

   public InvocationExpression(int lineNum, String name,
      List<Expression> arguments)
   {
      super(lineNum);
      this.name = name;
      this.arguments = arguments;
   }

   public String naming() {
      return this.name;
   }

   public Type typing(Tristate ts) {
      Type retType;

      //Check that the function is known before checking args
      if(!(ts.fs().containsKey(this.name))) {
         retType = new NullType();
         System.out.println("The function doesn't exist at the time of calling");
         System.exit(1);
      }
      else {
         List<Type> params = ts.fs().get(this.name);
         retType = params.get(0);

         int len = params.size() - 1;
         if(len != this.arguments.size()) {
            System.out.println("Argument count mismatch for func " + this.name + ".");
            System.exit(1);
         }

         //Each argument has to match the corresponding parameter
         for(int i = 0; i < len; i++) {
            Expression e = this.arguments.get(i);
            Type t1 = e.typing(ts);
            Type t2 = params.get(i+1);

            //Check if null was passed for a struct and only a struct
            if(t1 instanceof NullType) {
               if(!(t2 instanceof StructType)) {
                  System.out.println("Null was passed for an non-struct arg");
                  System.exit(1);
               }
               continue;
            }

            if(!(t1.getClass() == t2.getClass())) {
               System.out.println("The argument type doesn't match a parameter");
               System.exit(1);
            }

         }
      }

      return retType;
   }

   @Override
   public Operand translate(BBlock cur) {
      return emit(cur, true);
   }

   public Operand emit(BBlock cur, boolean keepResult) {
      List<Type> sig = cur.tc.fs.get(this.name);
      if (sig == null) {
         throw new IllegalStateException("Unknown call");
      }

      //Translate and coerce arguments before making the call
      ArrayList<Operand> args = new ArrayList<>();
      for (int i = 0; i < this.arguments.size(); i++) {
         Operand arg = this.arguments.get(i).translate(cur);
         arg = this.coerce(arg, sig.get(i + 1).translate(), cur);

         args.add(arg);
      }

      Type ret = sig.get(0);
      //Void calls never produce an operand
      if (ret instanceof VoidType) {
         callInstruction call = callInstruction.voidCall(this.name, args.toArray(new Operand[0]));
         cur.addBody(call);
         return null;
      }

      llvm.type.Type rt = ret.translate();
      //Statement calls can ignore the returned value
      if (!keepResult) {
         callInstruction call = callInstruction.plainCall(rt, this.name, args.toArray(new Operand[0]));
         cur.addBody(call);
         return null;
      }

      //Expression calls need a target register
      RegisterOperand res = new RegisterOperand();
      res.t = rt;
      callInstruction call = callInstruction.valueCall(res, rt, this.name, args.toArray(new Operand[0]));
      cur.addBody(call);
      return res;
   }

   //This is copied over since the args need to be right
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

package ast;

import llvm.BBlock;
import llvm.instruction.gepInstruction;
import llvm.instruction.loadInstruction;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.PtrType;

public class DotExpression
   extends AbstractExpression
{
   private final Expression left;
   private final String id;

   public DotExpression(int lineNum, Expression left, String id)
   {
      super(lineNum);
      this.left = left;
      this.id = id;
   }

   public String naming() {
      return this.id;
   }

   public Expression gather() {
      return this.left;
   }

   public Type typing(Tristate ts) {
      Type t = this.left.typing(ts);

      if (t instanceof StructType st) {
         if (ts.st().containsKey(st.naming()) && ts.st().get(st.naming()).containsKey(this.id)) {
            return ts.st().get(st.naming()).get(this.id);
         }
      }

      System.out.println("Bad dot");
      System.exit(1);

      //It shouldn't get here
      return new NullType();
   }

   @Override
   public Operand translate(BBlock cur) {
      //Get the address first, then load the field value
      RegisterOperand addr = fieldAddress(this.left, this.id, cur);
      PtrType ptrType = (PtrType)addr.getType();

      RegisterOperand res = new RegisterOperand();
      res.t = ptrType.getBase();

      loadInstruction load = new loadInstruction();
      load.res = res;
      load.t = ptrType;
      load.op = addr;
      cur.addBody(load);

      return res;
   }

   public static RegisterOperand fieldAddress(Expression left, String id, BBlock cur) {
      //Work out which struct type owns this field
      Type leftType = sourceType(left, cur);
      if (!(leftType instanceof StructType astSt)) {
         throw new IllegalStateException("Bad dot");
      }

      //Find the LLVM struct and the field index
      llvm.type.StructType st = cur.tc.lst.get(astSt.naming());
      if (st == null || !st.fieldIndex.containsKey(id)) {
         throw new IllegalStateException("Bad field");
      }

      //Translate the base expression into the struct pointer
      Type fieldAstType = cur.tc.st.get(astSt.naming()).get(id);
      llvm.type.Type fieldType = fieldAstType.translate();
      Operand base = left.translate(cur);

      //Use GEP to make the field address
      RegisterOperand addr = new RegisterOperand();
      addr.t = new PtrType(fieldType);

      gepInstruction gep = new gepInstruction();
      gep.res = addr;
      gep.st = st;
      gep.value = base;
      gep.index = st.fieldIndex.get(id);
      gep.resultType = (PtrType)addr.t;
      cur.addBody(gep);

      return addr;
   }

   private static Type sourceType(Expression exp, BBlock cur) {
      //Identifiers can be found directly in the variable table
      if (exp instanceof IdentifierExpression id) {
         Type t = cur.tc.vt.get(id.naming());
         if (t != null) {
            return t;
         }
      }

      //Nested dots follow the struct table one field at a time
      if (exp instanceof DotExpression dot) {
         Type leftType = sourceType(dot.gather(), cur);
         if (leftType instanceof StructType st) {
            return cur.tc.st.get(st.naming()).get(dot.naming());
         }
      }

      //New expressions have the type they allocate
      if (exp instanceof NewExpression ne) {
         return new StructType(-1, ne.naming());
      }

      //Calls use the return type from the function signature
      if (exp instanceof InvocationExpression inv) {
         if (cur.tc.fs.containsKey(inv.naming())) {
            return cur.tc.fs.get(inv.naming()).get(0);
         }
      }

      throw new IllegalStateException("Bad type");
   }
}

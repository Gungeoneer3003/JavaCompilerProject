package ast;

import llvm.BBlock;
import llvm.instruction.BinaryInstruction;
import llvm.operand.LiteralOperand;
import llvm.operand.NullOperand;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

import static llvm.instruction.BopTag.*;

public class BinaryExpression
   extends AbstractExpression
{
   private final Operator operator;
   private final Expression left;
   private final Expression right;

   private BinaryExpression(int lineNum, Operator operator,
      Expression left, Expression right)
   {
      super(lineNum);
      this.operator = operator;
      this.left = left;
      this.right = right;
   }

   public static BinaryExpression create(int lineNum, String opStr,
      Expression left, Expression right)
   {
      switch (opStr)
      {
         case TIMES_OPERATOR:
            return new BinaryExpression(lineNum, Operator.TIMES, left, right);
         case DIVIDE_OPERATOR:
            return new BinaryExpression(lineNum, Operator.DIVIDE, left, right);
         case PLUS_OPERATOR:
            return new BinaryExpression(lineNum, Operator.PLUS, left, right);
         case MINUS_OPERATOR:
            return new BinaryExpression(lineNum, Operator.MINUS, left, right);
         case LT_OPERATOR:
            return new BinaryExpression(lineNum, Operator.LT, left, right);
         case LE_OPERATOR:
            return new BinaryExpression(lineNum, Operator.LE, left, right);
         case GT_OPERATOR:
            return new BinaryExpression(lineNum, Operator.GT, left, right);
         case GE_OPERATOR:
            return new BinaryExpression(lineNum, Operator.GE, left, right);
         case EQ_OPERATOR:
            return new BinaryExpression(lineNum, Operator.EQ, left, right);
         case NE_OPERATOR:
            return new BinaryExpression(lineNum, Operator.NE, left, right);
         case AND_OPERATOR:
            return new BinaryExpression(lineNum, Operator.AND, left, right);
         case OR_OPERATOR:
            return new BinaryExpression(lineNum, Operator.OR, left, right);
         default:
            throw new IllegalArgumentException();
      }
   }

   private static final String TIMES_OPERATOR = "*";
   private static final String DIVIDE_OPERATOR = "/";
   private static final String PLUS_OPERATOR = "+";
   private static final String MINUS_OPERATOR = "-";
   private static final String LT_OPERATOR = "<";
   private static final String LE_OPERATOR = "<=";
   private static final String GT_OPERATOR = ">";
   private static final String GE_OPERATOR = ">=";
   private static final String EQ_OPERATOR = "==";
   private static final String NE_OPERATOR = "!=";
   private static final String AND_OPERATOR = "&&";
   private static final String OR_OPERATOR = "||";




   //Give the resulting expression type
   public Type typing(Tristate ts) {
      Type L = this.left.typing(ts);
      Type R = this.right.typing(ts);

      BinaryRecord br = new BinaryRecord(this.operator, L, R);

      //Similar to 430, do a switch with multiple parts
      //This switch is essentially a pattern match
      switch (br) {
         //Integer operations
         case BinaryRecord(Operator op, IntType x, IntType y): {
            //Arithmetic
            if (op == Operator.TIMES)
               return new IntType();
            if (op == Operator.DIVIDE)
               return new IntType();
            if (op == Operator.PLUS)
               return new IntType();
            if (op == Operator.MINUS)
               return new IntType();

            //Relational
            if(op == Operator.GT)
               return new BoolType();
            if(op == Operator.GE)
               return new BoolType();
            if(op == Operator.LT)
               return new BoolType();
            if(op == Operator.LE)
               return new BoolType();
            if(op == Operator.EQ)
               return new BoolType();
            if(op == Operator.NE)
               return new BoolType();

            //No operators left
            //It shouldn't get here
            System.out.println("Invalid operator found for two ints");
            System.exit(1);
            break; //redundant?
         }
         //Boolean Operations
         case BinaryRecord(Operator op, BoolType x, BoolType y): {
            //Logic
            if (op == Operator.AND)
               return new BoolType();
            if (op == Operator.OR)
               return new BoolType();

            //Equality
            if(op == Operator.EQ)
               return new BoolType();
            if(op == Operator.NE)
               return new BoolType();

            //No operators left
            //It shouldn't get here
            System.out.println("Invalid operator found for two bools");
            System.exit(1);
            break; //redundant?
         }
         //Struct operations
         case BinaryRecord(Operator op, StructType a, StructType b): {
            //Only EQ/NE
            String nameA = a.naming();
            String nameB = b.naming();

            if (!(nameA.equals(nameB))) {
               System.out.println("The two structs are of different type");
               System.exit(1);
            }

            if(op == Operator.EQ)
               return new BoolType();
            if(op == Operator.NE)
               return new BoolType();

            //No operators left
            //It shouldn't get here
            System.out.println("Invalid operator found for two bools");
            System.exit(1);
            break; //redundant?
         }
         case BinaryRecord(Operator op, NullType a, StructType b): {
            //Only EQ/NE
            if(op == Operator.EQ)
               return new BoolType();
            if(op == Operator.NE)
               return new BoolType();

            //No operators left
            //It shouldn't get here
            System.out.println("Invalid operator found for two bools");
            System.exit(1);
            break; //redundant?
         }
         case BinaryRecord(Operator op, NullType a, NullType b): {
            //Only EQ/NE
            if(op == Operator.EQ)
               return new BoolType();
            if(op == Operator.NE)
               return new BoolType();

            //No operators left
            //It shouldn't get here
            System.out.println("Invalid operator found for two bools");
            System.exit(1);
            break; //redundant?
         }
         case BinaryRecord(Operator op, StructType a, NullType b): {
            //Only EQ/NE
            if(op == Operator.EQ)
               return new BoolType();
            if(op == Operator.NE)
               return new BoolType();

            //No operators left
            //It shouldn't get here
            System.out.println("Invalid operator found for two bools");
            System.exit(1);
            break; //redundant?
         }
         default: {
            //This means void is never touched
            System.out.println("There's no valid operation combinations left");
            System.exit(1);
         }
      }

      //It shouldn't get here, but need to make Java happy
      return new NullType();
   }

   public RegisterOperand translate(BBlock cur) {
      //Get left and right operands
      Operand L = this.left.translate(cur);
      Operand R = this.right.translate(cur);

      //Check null...
      if (L instanceof NullOperand && R instanceof NullOperand) {
         llvm.type.PtrType i8ptr = new llvm.type.PtrType(new llvm.type.IntType(8));
         ((NullOperand)L).t = i8ptr;
         ((NullOperand)R).t = i8ptr;
      }
      else if (L instanceof NullOperand) {
         ((NullOperand)L).t = R.getType();
      }
      else if (R instanceof NullOperand) {
         ((NullOperand)R).t = L.getType();
      }

      //If this is boolean op, then make both i1
      if (this.operator == Operator.AND || this.operator == Operator.OR) {
         L = this.asI1(L, cur);
         R = this.asI1(R, cur);
      }
      //Boolean equality
      else if ((this.operator == Operator.EQ || this.operator == Operator.NE)
              && ("i1".equals(L.getType().toString()) || "i1".equals(R.getType().toString()))) {
         L = this.asI1(L, cur);
         R = this.asI1(R, cur);
      }

      llvm.type.Type t = L.getType(); //Pick one of the operand's types to use

      RegisterOperand target = new RegisterOperand();

      //Make the instr
      BinaryInstruction inst = new BinaryInstruction();
      inst.res = target;
      inst.t = t;
      inst.left = L;
      inst.right = R;

      switch(this.operator) {
         case PLUS -> inst.op = ADD;
         case TIMES -> inst.op = MUL;
         case DIVIDE -> inst.op = SDIV;
         case MINUS -> inst.op = SUB;
         case AND -> inst.op = AND;
         case OR -> inst.op = OR;
         case LT -> inst.op = SLT;
         case GT -> inst.op = SGT;
         case LE -> inst.op = SLE;
         case GE -> inst.op = SGE;
         case EQ -> inst.op = EQ;
         case NE -> inst.op = NE;
      }

      //If the op was a comparison, then it should be i1
      target.t = inst.op.isComp() ? new llvm.type.IntType(1) : t;

      cur.addBody(inst);
      return target;
   }

   //Almost the same thing as in abstractStatement, but need it here for bool operands
   private Operand asI1(Operand val, BBlock cur) {
      if ("i1".equals(val.getType().toString())) {
         return val;
      }

      LiteralOperand zero = new LiteralOperand();
      zero.value = 0;
      zero.t = val.getType();

      RegisterOperand res = new RegisterOperand();
      res.t = new llvm.type.IntType(1);

      BinaryInstruction cmp = new BinaryInstruction();
      cmp.res = res;
      cmp.op = NE;
      cmp.t = val.getType();
      cmp.left = val;
      cmp.right = zero;
      cur.addBody(cmp);

      return res;
   }
}

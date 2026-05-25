package ast;

import llvm.BBlock;
import llvm.instruction.BinaryInstruction;
import llvm.instruction.BopTag;
import llvm.operand.LiteralOperand;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

public class UnaryExpression
   extends AbstractExpression
{
   private final Operator operator;
   private final Expression operand;

   private UnaryExpression(int lineNum, Operator operator, Expression operand)
   {
      super(lineNum);
      this.operator = operator;
      this.operand = operand;
   }

   public static UnaryExpression create(int lineNum, String opStr,
      Expression operand)
   {
      if (opStr.equals(NOT_OPERATOR))
      {
         return new UnaryExpression(lineNum, Operator.NOT, operand);
      }
      else if (opStr.equals(MINUS_OPERATOR))
      {
         return new UnaryExpression(lineNum, Operator.MINUS, operand);
      }
      else
      {
         throw new IllegalArgumentException();
      }
   }

   private static final String NOT_OPERATOR = "!";
   private static final String MINUS_OPERATOR = "-";

   public static enum Operator
   {
      NOT, MINUS
   }

   public Type typing(Tristate ts) {
      Type x = this.operand.typing(ts);

      if(this.operator == Operator.NOT) {
         if(!(x instanceof BoolType)) {
            System.out.println("Only boolean operands for the NOT operator.");
            System.exit(1);
         }
      }

      if(this.operator == Operator.MINUS) {
         if(!(x instanceof IntType)) {
            System.out.println("Only integer operands for the unary - operator.");
            System.exit(1);
         }
      }

      return x;
   }

   public Operand translate(BBlock cur) {
      //Translate the operand first, then apply the unary operation
      Operand op = this.operand.translate(cur);
      llvm.type.Type t = op.getType();
      RegisterOperand target = new RegisterOperand();
      target.t = t;
      LiteralOperand dummyValue = new LiteralOperand();
      dummyValue.t = t;

      if(this.operator == Operator.MINUS) {
         //0 - x gives the negated value
         BinaryInstruction Subtract = new BinaryInstruction();
         dummyValue.value = 0;

         Subtract.left = dummyValue;
         Subtract.right = op;
         Subtract.op = BopTag.SUB;
         Subtract.t = t;
         Subtract.res = target;

         cur.addBody(Subtract);
      }
      if(this.operator == Operator.NOT) {
         //1 ^ x flips a boolean value
         BinaryInstruction XOR = new BinaryInstruction();
         dummyValue.value = 1;   // 1 ^ x is the same as !x

         XOR.left = dummyValue;
         XOR.right = op;
         XOR.op = BopTag.XOR;
         XOR.t = t;
         XOR.res = target;

         cur.addBody(XOR);
      }

      return target;
   }
}

package ast;

import llvm.BBlock;
import llvm.instruction.BinaryInstruction;
import llvm.instruction.BopTag;
import llvm.operand.LiteralOperand;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

public abstract class AbstractStatement
   implements Statement
{
   private final int lineNum;

   public AbstractStatement(int lineNum)
   {
      this.lineNum = lineNum;
   }

   //Get the statement just as a condition for conditional statements
   //This is for something like "if (a = 5)"
   //It should only be false if it ends up being 0
   protected Operand asCond(Expression exp, BBlock cur) {
      //Get the left operand
      Operand val = exp.translate(cur);

      //Check if it's i1
      if ("i1".equals(val.getType().toString())) {
         return val;
      }

      //Have a empty operand
      LiteralOperand zero = new LiteralOperand();
      zero.value = 0;
      zero.t = val.getType();

      //Use the right operand
      RegisterOperand res = new RegisterOperand();
      res.t = new llvm.type.IntType(1);

      //Make the statement into a binary instr
      BinaryInstruction cmp = new BinaryInstruction();
      cmp.res = res;
      cmp.op = BopTag.NE;
      cmp.t = val.getType();
      cmp.left = val;
      cmp.right = zero;
      cur.addBody(cmp);

      return res;
   }
}

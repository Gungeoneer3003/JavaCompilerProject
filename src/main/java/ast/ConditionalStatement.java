package ast;

import llvm.BBlock;
import llvm.instruction.CondBrInstruction;
import llvm.instruction.brInstruction;

import java.util.HashMap;

public class ConditionalStatement
   extends AbstractStatement
{
   private final Expression guard;
   private final Statement thenBlock;
   private final Statement elseBlock;

   public ConditionalStatement(int lineNum, Expression guard,
      Statement thenBlock, Statement elseBlock)
   {
      super(lineNum);
      this.guard = guard;
      this.thenBlock = thenBlock;
      this.elseBlock = elseBlock;
   }

   public void check(Tristate ts, Ret r) {
      Type g = this.guard.typing(ts);

      if (!(g instanceof BoolType)) {
         System.out.println("This conditional statement requires a boolean guard");
         System.exit(1);
      }

      this.thenBlock.check(ts, r);
      Boolean ThenRet = r.flag;
      r.flag = false;


      this.elseBlock.check(ts, r);
      r.flag &= ThenRet;
   }

   public BBlock translate(BBlock cur) {
      //Add the instructions for the branching
      //No matter how complex the expression is, it should return one operand
      CondBrInstruction cbr = new CondBrInstruction();
      cbr.cond = this.asCond(this.guard, cur);
      cur.addBody(cbr);

      //True branch
      BBlock thenEntry = new BBlock(cur.tc);
      thenEntry.addPred(cur);
      cur.addSucc(thenEntry);
      thenEntry.seal();

      BBlock thenExit = this.thenBlock.translate(thenEntry);

      //False Branch
      BBlock elseEntry = new BBlock(cur.tc);
      elseEntry.addPred(cur);
      cur.addSucc(elseEntry);
      elseEntry.seal();

      BBlock elseExit = this.elseBlock.translate(elseEntry);

      //Connecting both back together
      BBlock end = new BBlock(cur.tc);

      if (!thenExit.isTerminated()) {
         thenExit.addSucc(end);
         end.addPred(thenExit);

         brInstruction br = new brInstruction();
         br.dest = end;
         thenExit.addBody(br);
      }

      if (!elseExit.isTerminated()) {
         elseExit.addSucc(end);
         end.addPred(elseExit);

         brInstruction br = new brInstruction();
         br.dest = end;
         elseExit.addBody(br);
      }

      //Make the final links with the cbr
      cbr.iftrue = thenEntry;
      cbr.iffalse = elseEntry;

      end.seal();

      return end;
   }
}

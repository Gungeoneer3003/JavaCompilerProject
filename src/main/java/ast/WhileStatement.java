package ast;

import llvm.BBlock;
import llvm.instruction.CondBrInstruction;
import llvm.instruction.brInstruction;

public class WhileStatement
   extends AbstractStatement
{
   private final Expression guard;
   private final Statement body;

   public WhileStatement(int lineNum, Expression guard, Statement body) {
      super(lineNum);
      this.guard = guard;
      this.body = body;
   }

   public void check(Tristate ts, Ret r) {
      Type t = this.guard.typing(ts);

      if(!(t instanceof BoolType)) {
         System.out.println("Boolean guard required for while statement");
         System.exit(1);
      }

      this.body.check(ts, r);
      r.flag = false; //There could be a ret statement
   }

   public BBlock translate(BBlock cur) {
      // Keep the loop guard separate so back edges do not re-run setup code.
      BBlock guardBlock = new BBlock(cur.tc);
      if (!cur.isTerminated()) {
         cur.addSucc(guardBlock);
         guardBlock.addPred(cur);

         brInstruction jump = new brInstruction();
         jump.dest = guardBlock;
         cur.addBody(jump);
      }

      //Add the instruction for the looping
      CondBrInstruction cbr = new CondBrInstruction();
      cbr.cond = this.asCond(this.guard, guardBlock);
      guardBlock.addBody(cbr);

      //Create the loop block and populate it
      //Also populate it with the cbr again
      BBlock loop = new BBlock(cur.tc);

      BBlock loopExit = this.body.translate(loop);

      BBlock exit = new BBlock(cur.tc);

      //Linking for cfg
      guardBlock.addSucc(loop);
      guardBlock.addSucc(exit);

      if (!loopExit.isTerminated()) {
         loopExit.addSucc(guardBlock);
         guardBlock.addPred(loopExit);

         brInstruction back = new brInstruction();
         back.dest = guardBlock;
         loopExit.addBody(back);
      }

      loop.addPred(guardBlock);
      exit.addPred(guardBlock);

      //Linking for cbr
      cbr.iffalse = exit;
      cbr.iftrue = loop;

      return exit;
   }
}

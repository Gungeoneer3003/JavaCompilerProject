package ast;

import llvm.BBlock;
import llvm.instruction.CondBrInstruction;
import llvm.instruction.PhiInstruction;
import llvm.instruction.brInstruction;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

import java.util.HashMap;
import java.util.Map;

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

      //Need this here so it's accessible later
      //Keep a hash table of which vars have which phi's
      Map<String, PhiInstruction> varPhis = new HashMap<>();

      //Add some phi's here within the guard block
      if(cur.tc.ur) {
         for(String varName : cur.tc.regVars) {
            Operand beforeLoop = cur.readVar(varName);

            //Doesn't have a val, so no need for a phi
            if (beforeLoop == null)
               continue;

            RegisterOperand res = new RegisterOperand();
            res.t = cur.tc.vt.get(varName).translate();

            PhiInstruction phi = new PhiInstruction();
            phi.res = res;
            phi.t = res.t;
            phi.add(beforeLoop, cur.naming());

            //Add the phi to the guard block
            guardBlock.addPhi(phi);
            guardBlock.writeVar(varName, res);

            varPhis.put(varName, phi);
         }
      }

      //Add the instruction for the looping
      CondBrInstruction cbr = new CondBrInstruction();
      cbr.cond = this.asCond(this.guard, guardBlock);
      guardBlock.addBody(cbr);

      //Create the loop block and populate it
      //Linking for cfg comes first because of the phi instructions
      //Also populate it with the cbr again
      BBlock loop = new BBlock(cur.tc);
      loop.addPred(guardBlock);
      guardBlock.addSucc(loop);

      BBlock exit = new BBlock(cur.tc);
      exit.addPred(guardBlock);
      guardBlock.addSucc(exit);

      //Translate the body of the loop
      BBlock loopExit = this.body.translate(loop);

      if (!loopExit.isTerminated()) {
         loopExit.addSucc(guardBlock);
         guardBlock.addPred(loopExit);

         brInstruction back = new brInstruction();
         back.dest = guardBlock;
         loopExit.addBody(back);
      }




      //Linking for cbr
      cbr.iffalse = exit;
      cbr.iftrue = loop;

      if (cur.tc.ur) {
         //Now go through each var to see which one was affected
         for (String name : varPhis.keySet()) {
            Operand op = loopExit.readVar(name);

            //If it's not null, then there's a phi instruction to add
            if (op != null)
               varPhis.get(name).add(op, loopExit.naming());
         }
      }

      return exit;
   }
}

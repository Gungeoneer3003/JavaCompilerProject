package ast;

import llvm.BBlock;

import java.util.List;
import java.util.ArrayList;

public class BlockStatement
   extends AbstractStatement
{
   private final List<Statement> statements;

   public BlockStatement(int lineNum, List<Statement> statements)
   {
      super(lineNum);
      this.statements = statements;
   }

   public static BlockStatement emptyBlock()
   {
      return new BlockStatement(-1, new ArrayList<>());
   }

   public void check(Tristate ts, Ret r) {
      for(Statement s : this.statements) {
         s.check(ts, r);
      }
   }

   public BBlock translate(BBlock bb) {
      BBlock cur = bb;

      //Go through each statement and add it to the current block
      //If the block changes, then that will be cur
      for(Statement s : this.statements) {
         cur = s.translate(cur);
      }

      return cur;
   }
}

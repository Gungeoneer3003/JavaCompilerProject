package ast;

import llvm.BBlock;
import llvm.instruction.InstrTag;
import llvm.instruction.TernaryInstruction;
import llvm.operand.NullOperand;
import llvm.instruction.storeInstruction;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.PtrType;

public class AssignmentStatement
   extends AbstractStatement
{
   private final Lvalue target;
   private final Expression source;

   public AssignmentStatement(int lineNum, Lvalue target, Expression source)
   {
      super(lineNum);
      this.target = target;
      this.source = source;
   }

   public void check(Tristate ts, Ret r) {
      Type left = target.typing(ts);
      Type right = source.typing(ts);

      if(left instanceof StructType && right instanceof NullType) {
         return;
      }

      //Check if they're the same type
      if(left.getClass() != right.getClass()) {
         System.out.println("Type mismatch");
         System.exit(1);
      }
      else {
         //Check if left is a struct
         if(left instanceof StructType LStruct) {
            //Check if right is a struct
            if (right instanceof StructType RStruct) {
               //They have to have the same type name
               if(!(LStruct.naming().equals(RStruct.naming()))) {
                  System.out.println("Struct mismatch");
                  System.exit(1);
               }
               //If it gets here, then everything is good
            }
            //Right is not a struct, but check if it's not null
            else if (!(right instanceof NullType)) {
               System.out.println("Bad struct assign");
               System.exit(1);
            }
            //It was null
         }

         //L+R are two primitive data types that match
      }


   }

   //The idea here is store something in the var
   //So the expression should be evaluated, with all instructions needed
   //then have a store instr at the end
   //cur should be the same block
   public BBlock translate(BBlock cur) {
      Operand val = this.source.translate(cur);

      //Check if this is SSA or not
      if(cur.tc.ur
              && this.target instanceof LvalueId lv
              && cur.tc.regVars.contains(lv.naming()))
      {
         String name = lv.naming();

         llvm.type.Type expectedType = cur.tc.vt.get(name).translate();
         val = this.coerce(val, expectedType, cur);
         cur.writeVar(name, val);

      }
      else {
         //Get the val and slot where it's going
         RegisterOperand slot = this.target.address(cur);

         //Figure out what kind of slot is needed
         PtrType slotType = (PtrType) slot.getType();
         val = this.coerce(val, slotType.getBase(), cur);

         //Set up the store instruction
         storeInstruction si = new storeInstruction();
         si.leftType = slotType.getBase();
         si.left = val;
         si.rightType = slotType;
         si.right = slot;
         cur.addBody(si);
      }

      return cur;
   }

   //Force operands to be the right type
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

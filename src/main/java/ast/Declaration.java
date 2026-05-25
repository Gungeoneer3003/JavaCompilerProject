package ast;

import llvm.BBlock;
import llvm.instruction.AllocaInstruction;
import llvm.operand.RegisterOperand;
import llvm.type.PtrType;

import java.util.HashMap;

public class Declaration
{
   private final int lineNum;
   private final Type type;
   private final String name;

   public Declaration(int lineNum, Type type, String name)
   {
      this.lineNum = lineNum;
      this.type = type;
      this.name = name;
   }

   public Type gather() {
      return this.type;
   }

   public String naming() {
      return this.name;
   }

   public void check(HashMap<String, Type> s, HashMap<String, HashMap<String, Type>> st) {
      String varName = this.name;
      Type varType = this.type;

      //Check if this name was already declared in this scope
      if(s.containsKey(varName)) {
         System.out.println("There's already a variable called " + varName);
         System.exit(1);
      }

      //Check if the declared type is valid
      varType.check(st);

      //Add the new variable to the current scope
      s.put(varName, varType);
   }

   public RegisterOperand translate(BBlock cur) {
      RegisterOperand ro = new RegisterOperand();
      llvm.type.Type baseType = this.type.translate();

      //Global declarations do not need an alloca
      if (cur == null) {
         ro.name = this.name;
         ro.t = baseType;
         return ro;
      }

      //Locals become stack slots
      ro.name = "%" + this.name;
      ro.t = new PtrType(baseType);

      //Add the alloca to the function entry block
      AllocaInstruction alloca = new AllocaInstruction();
      alloca.res = ro;
      alloca.t = baseType;
      cur.addBody(alloca);

      //Remember where this variable lives for loads and stores
      if (cur.tc != null) {
         cur.tc.ss.put(this.name, ro);
      }

      return ro;
   }
}

package ast;

import llvm.type.StructType;

import java.util.HashMap;
import java.util.List;

public class TypeDeclaration
{
   private final int lineNum;
   private final String name;
   private final List<Declaration> fields;

   public TypeDeclaration(int lineNum, String name, List<Declaration> fields)
   {
      this.lineNum = lineNum;
      this.name = name;
      this.fields = fields;
   }

   public List<Declaration> gather() {
      return this.fields;
   }

   public String naming() {
      return this.name;
   }

   public void check(HashMap<String, Type> sf, HashMap<String, HashMap<String, Type>> st) {
      //Check each part of the struct internally
      for (Declaration t : this.fields) {
         //Gather
         String varName = t.naming();
         Type varType = t.gather();

         //Check if it's in the table already
         if(sf.containsKey(varName)) {
            System.out.println("The data member " + varName + " is already in this struct!");
            System.exit(1);
         }

         //Add it to the table
         sf.put(varName, varType);

         //Check if it's a struct and if it exists in the table
         varType.check(st);
      }
   }

   public StructType translate() {
      //Make the LLVM struct shell first
      StructType st = new StructType("%struct." + this.name);


      //Add fields in source order so GEP indices line up
      for (Declaration t : this.fields) {
         llvm.type.Type Ty = t.gather().translate();

         st.members.add(Ty);
         st.fieldIndex.put(t.naming(), st.count++); //Make it possible to find it later
      }

      return st;
   }
}

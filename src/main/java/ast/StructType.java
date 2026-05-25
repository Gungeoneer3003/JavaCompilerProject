package ast;

public class StructType
   implements Type
{
   private final int lineNum;
   private final String name;

   public StructType(int lineNum, String name)
   {
      this.lineNum = lineNum;
      this.name = name;
   }

   public String naming() {
      return this.name;
   }

   @Override
   public llvm.type.Type translate() {
      return new llvm.type.PtrType(new llvm.type.StructType("%struct."+this.name));
   }
}

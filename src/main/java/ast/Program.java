package ast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Program
{
   private final List<TypeDeclaration> types;
   private final List<Declaration> decls;
   private final List<Function> funcs;

   public Program(List<TypeDeclaration> types, List<Declaration> decls,
      List<Function> funcs)
   {
      this.types = types;
      this.decls = decls;
      this.funcs = funcs;
   }

   public List<Declaration> gatherDecls()       {return this.decls;}
   public List<TypeDeclaration> gatherTypes()   {return this.types;}
   public List<Function> gatherFuncs()          {return this.funcs;}

   public void check(ScopeList sl, HashMap<String, HashMap<String, Type>> st) {
      HashMap<String, Type> s = new HashMap<>();

      for (TypeDeclaration t : this.types) {
         //Gather to add to the struct table
         String typeName = t.naming();
         HashMap<String, Type> sf = new HashMap<>();

         //Check if it's there first
         if(st.containsKey(typeName)) {
            System.out.println("The struct already exists!");
            System.exit(1);
         }

         //Add the data to the table
         st.put(typeName, sf);

         //Check each member after adding
         t.check(sf, st);
      }

      for (Declaration d : this.decls) {
         d.check(s, st);
      }

         /*
         It's not really specified if there's any inner function declarations.
         Hopefully that would be dealt with as a declaration
         or at least dealt with in a similar fashion
         For now, a state list is implemented to allow local
         vs. global scoping
         */

         /*
         Need to add the function somewhere so it can be called
         So I could make a function type (a closure)
         But I think it would be easier to make a new namespace
         Semantic #1 doesn't specify a function name can't be a variable name after all
         This is type checking so it doesn't have to actually call it
          */

      sl.addScope(s);

      //All functions have to be type checked, added somewhere, then internally checked
      //Semantics doesn't mention anything about prototypes, so they should be sequential
      HashMap<String, List<Type>> fs = new HashMap<>();
      Boolean MainPresent = false;

      //Check Return Pathing
      Ret r = new Ret();
      r.flag = false;

      for (Function f : this.funcs) {
         //Function overloading isn't allowed because of Semantic #1
         String funcName = f.naming();
         if(fs.containsKey(funcName)) {
            System.out.println("There's already a function called " + funcName);
            System.exit(1);
         }

         HashMap<String, Type> funcLocals = new HashMap<>();
         List<Type> funcParams = new ArrayList<>();

         //Check the ret type as well
         Type retType = f.getRetType();
         retType.check(st);
         funcParams.add(retType); //effectively the first param is not a param


         List<Declaration> params = f.gatherParams();
         for (Declaration d : params) {
            d.check(funcLocals, st);
            Type t = d.gather();
            funcParams.add(t);
         }

         //This goes after parameters for Semantic #2
         //That way, locals can't hide parameters
         List<Declaration> locals = f.gatherLocals();
         for (Declaration d : locals)
            d.check(funcLocals, st);
         funcLocals.put("_retType", retType);

         //Add the states to appropriate structures
         fs.put(funcName, funcParams); //To tell params in order
         sl.addScope(funcLocals);   //To provide scoping

         //At this point the typing is good and funcState is accurate
         //Perform a bunch of checks on the body
         //Functions for checking the body will be in statement
         Statement body = f.gatherBody();

         Tristate ts = new Tristate(sl, st, fs);

         System.out.println("I'm about to go check " + funcName + "!");
         body.check(ts, r);

         if(!(r.flag)) {
            System.out.println("This function does not have a return equivalent statement");
         }

         //Remove the current local scope and move on
         sl.pop();

         if (funcName.equals("main"))
            MainPresent = true;
      }

      if(MainPresent)
         System.out.println("No issue found in program");
      else
         System.out.println("Main function was not found.");

   }

}

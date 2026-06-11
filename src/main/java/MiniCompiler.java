import arm.ArmGen;
import ast.ScopeList;
import ast.Type;
import llvm.CFG;
import llvm.CFGArgs;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;

import java.io.*;
import javax.json.JsonValue;

import java.util.HashMap;

//Added libraries for pretty print of json
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import javax.json.*;
import javax.json.stream.JsonGenerator;

public class MiniCompiler
{
   public static void main(String[] args)
   {
      parseParameters(args);

      CommonTokenStream tokens = new CommonTokenStream(createLexer());
      MiniParser parser = new MiniParser(tokens);
      ParseTree tree = parser.program();

      if (parser.getNumberOfSyntaxErrors() == 0)
      {
         /*
            This visitor will create a JSON representation of the AST.
            This is primarily intended to allow use of languages other
            than Java.  The parser can thusly be used to generate JSON
            and the next phase of the compiler can read the JSON to build
            a language-specific AST representation.
         */
         MiniToJsonVisitor jsonVisitor = new MiniToJsonVisitor();
         JsonValue json = jsonVisitor.visit(tree);
         System.out.println(json);

         /*
         Make a pretty json
         */
         Map<String, Object> config =
                 Map.of(JsonGenerator.PRETTY_PRINTING, true);

         JsonWriterFactory writerFactory = Json.createWriterFactory(config);

         StringWriter sw = new StringWriter();
         try (JsonWriter jw = writerFactory.createWriter(sw)) {
            jw.write(json);
         }

         try {
            Files.writeString(
                    Path.of("pretty.json"),
                    sw.toString(),
                    StandardCharsets.UTF_8
            );
         } catch (IOException e) {
            e.printStackTrace();
         }

         /*
            This visitor will build an object representation of the AST
            in Java using the provided classes.
         */
         MiniToAstProgramVisitor programVisitor =
            new MiniToAstProgramVisitor();
         ast.Program program = programVisitor.visit(tree);

         //Set up hash tables and do a check
         ScopeList symbolTable = new ScopeList();
         HashMap<String, HashMap<String, Type>> structTable = new HashMap<>();

         program.check(symbolTable, structTable);

         CFGArgs arg = new CFGArgs(llvm, useReg, sscp, uce); //args is taken

         //Begin on creating a CFG and LLVM instructions
         //It should then print it to a new file
         //M3: Now check what mode it is and build that

         if(useReg)
            System.out.println("Yay we're using registers!");
         else
            System.out.println("I'm gonna use the stack...");

         CFG prog = new CFG(program, symbolTable, structTable, arg);
         prog.printOutput("CFGOutput.ll");

         if (!llvm)
            new ArmGen(regalloc).gen(prog, "CFGOutput.s");
      }
   }

   private static String _inputFile = null;
   private static Boolean useReg = true;
   private static Boolean sscp = false;
   private static Boolean uce = false;
   private static Boolean llvm = false;
   private static Boolean regalloc = true;

   private static void parseParameters(String [] args)
   {
      for (int i = 0; i < args.length; i++)
      {
         if (args[i].equals("-stack"))
            useReg = false;
         else if (args[i].equals("-register"))
            useReg = true;
         else if (args[i].equals("-llvm"))
            llvm = true;
         else if (args[i].equals("-no-regalloc"))
            regalloc = false;
         else if (args[i].equals("-sscp"))
            sscp = true;
         else if (args[i].equals("-uce"))
            uce = true;
         else if (args[i].charAt(0) == '-')
         {
            System.err.println("unexpected option: " + args[i]);
            System.exit(1);
         }
         else if (_inputFile != null)
         {
            System.err.println("too many files specified");
            System.exit(1);
         }
         else
         {
            _inputFile = args[i];
         }
      }
   }

   private static void error(String msg)
   {
      System.err.println(msg);
      System.exit(1);
   }

   private static MiniLexer createLexer()
   {
      try
      {
         CharStream input;
         if (_inputFile == null)
         {
            input = CharStreams.fromStream(System.in);
         }
         else
         {
            input = CharStreams.fromFileName(_inputFile);
         }
         return new MiniLexer(input);
      }
      catch (IOException e)
      {
         System.err.println("file not found: " + _inputFile);
         System.exit(1);
         return null;
      }
   }
}

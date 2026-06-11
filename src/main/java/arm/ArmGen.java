package arm;

import ast.Function;
import llvm.CFG;
import llvm.instruction.GlobalDeclInstruction;
import llvm.instruction.Instruction;

import java.io.IOException;
import java.io.PrintWriter;

//The goal of this class is to generate ARM assembly from the in-memory CFG
public class ArmGen {
    private final TypeLayout typeLayout = new TypeLayout();
    private final boolean allocateRegisters;

    public ArmGen() {
        this(true);
    }

    public ArmGen(boolean allocateRegisters) {
        this.allocateRegisters = allocateRegisters;
    }

    //The compiler builds the CFG first, then this backend translates that CFG to ARM
    public void gen(CFG cfg, String filename) {
        try (PrintWriter writer = new PrintWriter(filename)) {
            header(writer);
            genGlobals(writer, cfg);

            //Function code lives in the text section
            writer.println();
            writer.println("\t.text");

            //Go through each function and generate the arm translation
            for (Function function : cfg.getFunctions()) {
                new ArmFuncGen(writer, cfg, function, typeLayout, allocateRegisters).gen();
                writer.println();
            }
        }
        catch (IOException e) {
            throw new RuntimeException("failed to write ARM assembly: " + filename, e);
        }
    }

    //For anything that needs to be put at the top of an arm file
    private void header(PrintWriter writer) {
        writer.println("\t.arch armv8-a");
    }

    private void genGlobals(PrintWriter writer, CFG cfg) {
        //Global variable declarations become .comm storage, so type declarations do not emit ARM
        for (Instruction instruction : cfg.getGlobalInstructions()) {
            if (instruction instanceof GlobalDeclInstruction global) {
                writer.println("\t.comm\t" + globalName(global) + "," + globalSize(global) + "," + globalAlignment(global));
            }
        }
    }

    private String globalName(GlobalDeclInstruction global) {
        return global.var.name.startsWith("@") ? global.var.name.substring(1) : global.var.name;
    }

    private int globalSize(GlobalDeclInstruction global) {
        return typeLayout.sizeOf(global.var.t);
    }

    private int globalAlignment(GlobalDeclInstruction global) {
        return Math.max(global.alignment, 8);
    }
}

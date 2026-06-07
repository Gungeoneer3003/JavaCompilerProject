package llvm;

import ast.Declaration;
import ast.Function;
import ast.Program;
import ast.ScopeList;
import ast.Type;
import ast.TypeDeclaration;
import ast.VoidType;
import llvm.instruction.AllocaInstruction;
import llvm.instruction.GlobalDeclInstruction;
import llvm.instruction.Instruction;
import llvm.instruction.TypeInstruction;
import llvm.instruction.VoidRetInstruction;
import llvm.instruction.storeInstruction;
import llvm.operand.LiteralOperand;
import llvm.operand.NullOperand;
import llvm.operand.RegisterOperand;
import llvm.optimization.SSCP;
import llvm.optimization.UCE;
import llvm.type.PtrType;
import llvm.type.StructType;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CFG {
    //Global variable state
    Map<String, RegisterOperand> S = new HashMap<String, RegisterOperand>();
    //LLVM struct layouts
    Map<String, StructType> ST = new HashMap<String, StructType>();
    //Top-level instructions like globals and type declarations
    List<Instruction> globalI = new ArrayList<>();
    //Function entries by name
    Map<String, BBlock> funcMap = new HashMap<>();
    //Keep source order when printing functions
    List<Function> funcOrder = new ArrayList<>();
    TC tc;
    Boolean useReg = false;


    public CFG(Program p) {
        this(p, new ScopeList(), new HashMap<>(), new CFGArgs());
    }

    public CFG(Program p, ScopeList sl, HashMap<String, HashMap<String, Type>> st, CFGArgs args) {
        this.useReg = args.useRegs;
        this.tc = new TC(sl, st, buildFS(p), args);

        for(TypeDeclaration td : p.gatherTypes()) {
            StructType t = td.translate();
            String name = td.naming();

            //Add it to the struct table
            this.ST.put(name, t);
            this.tc.lst.put(name, t);

            //Add it to the global instructions
            TypeInstruction ti = new TypeInstruction();
            ti.name = t.naming();
            ti.members.addAll(t.members);
            this.globalI.add(ti);
        }

        for(Declaration d : p.gatherDecls()) {
            RegisterOperand r = d.translate(null);
            String name = d.naming();

            //Add it to the global state
            this.S.put(name, r);
            this.tc.vt.put(name, d.gather());

            RegisterOperand globalSlot = new RegisterOperand();
            globalSlot.name = "@" + name;
            globalSlot.t = new PtrType(r.t);
            this.tc.ss.put(name, globalSlot);

            //Add it to the global instructions
            GlobalDeclInstruction gi = new GlobalDeclInstruction();
            gi.var = r;
            gi.common = true;
            gi.constant = false;
            gi.alignment = 4;

            if (r.t instanceof PtrType) {
                NullOperand nul = new NullOperand();
                nul.t = r.t;
                gi.initialVal = nul;
            }
            else {
                LiteralOperand zero = new LiteralOperand();
                zero.value = 0;
                zero.t = r.t;
                gi.initialVal = zero;
            }

            this.globalI.add(gi);
        }

        for(Function f : p.gatherFuncs()) {
            TC ftc = new TC(sl, st, this.tc.fs, args);
            ftc.lst.putAll(this.tc.lst);
            ftc.vt.putAll(this.tc.vt);
            ftc.ss.putAll(this.tc.ss);
            ftc.rt = f.getRetType();

            //Set up Entry and exit (reverse order per example)
            BBlock exit = new BBlock(ftc);
            BBlock entry = new BBlock(ftc);

            //Set up params
            for (Declaration d : f.gatherParams()) {
                ftc.vt.put(d.naming(), d.gather());
                llvm.type.Type bt = d.gather().translate();
                PtrType pt = new PtrType(bt);

                RegisterOperand slot = new RegisterOperand();
                slot.name = "%_P_" + d.naming();
                slot.t = pt;

                RegisterOperand incoming = new RegisterOperand();
                incoming.name = "%" + d.naming();
                incoming.t = bt;

                //If we're using regs, we don't need alloca+store for params
                if(!useReg) {
                    AllocaInstruction alloca = new AllocaInstruction();
                    alloca.res = slot;
                    alloca.t = bt;
                    entry.addBody(alloca);

                    storeInstruction store = new storeInstruction();
                    store.leftType = bt;
                    store.left = incoming;
                    store.rightType = pt;
                    store.right = slot;
                    entry.addBody(store);

                    ftc.ss.put(d.naming(), slot);
                }

                ftc.regVars.add(d.naming());
                entry.writeVar(d.naming(), incoming);
            }

            for (Declaration d : f.gatherLocals()) {
                ftc.vt.put(d.naming(), d.gather());
                ftc.regVars.add(d.naming());

                if(!useReg)
                    d.translate(entry);
            }

            //Now that we have all of the locals and params, seal the block
            entry.seal();

            BBlock last = f.gatherBody().translate(entry);
            if (f.getRetType() instanceof VoidType && !last.isTerminated()) {
                last.addBody(new VoidRetInstruction());
            }

            //Put the function on the hash map
            //Note: this could probably be a list
            String fname = f.naming();
            this.funcMap.put(fname, entry);
            this.funcOrder.add(f);
        }

        //Try the optimizations
        for (Function f : this.funcOrder) {
            List<BBlock> blocks = collectBlocks(this.funcMap.get(f.naming()));

            if (args.sscp)
                SSCP.run(blocks);

            if (args.uce)
                UCE.run(blocks);
        }
    }

    private HashMap<String, List<Type>> buildFS(Program p) {
        //Build the function signature table before lowering function bodies
        HashMap<String, List<Type>> fs = new HashMap<>();

        for (Function f : p.gatherFuncs()) {
            List<Type> sig = new ArrayList<>();
            sig.add(f.getRetType());

            for (Declaration d : f.gatherParams()) {
                sig.add(d.gather());
            }

            fs.put(f.naming(), sig);
        }

        return fs;
    }

    public void printOutput(String filename) {
        try (PrintWriter writer = new PrintWriter(filename)) {
            //Print struct types and globals first
            for(Instruction i : globalI)
                writer.println(i);

            //print function instructions including labels
            for (Function f : this.funcOrder) {
                printFunction(writer, f);
                writer.println();
            }

            printRuntimeDecls(writer);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean usesRegisters() {
        return this.useReg;
    }

    private void printFunction(PrintWriter writer, Function f) {
        //Write the function header
        writer.print("define ");
        writer.print(typeString(f.getRetType()));
        writer.print(" @");
        writer.print(f.naming());
        writer.print("(");

        List<Declaration> params = f.gatherParams();
        for (int i = 0; i < params.size(); i++) {
            if (i > 0) {
                writer.print(", ");
            }

            Declaration d = params.get(i);
            writer.print(d.gather().translate());
            writer.print(" %");
            writer.print(d.naming());
        }

        writer.println(")");
        writer.println("{");

        BBlock entry = this.funcMap.get(f.naming());
        //Print all reachable blocks from the entry
        for (BBlock bb : collectBlocks(entry)) {
            writer.print(bb);
        }

        writer.println("}");
    }

    private String typeString(Type t) {
        if (t instanceof VoidType) {
            return "void";
        }

        return t.translate().toString();
    }

    private List<BBlock> collectBlocks(BBlock entry) {
        //Flatten the CFG into a deterministic DFS order
        List<BBlock> ordered = new ArrayList<>();
        collectBlocks(entry, ordered, new HashMap<>());
        return ordered;
    }

    private void collectBlocks(BBlock bb, List<BBlock> ordered, HashMap<BBlock, Boolean> seen) {
        if (bb == null || seen.containsKey(bb)) {
            return;
        }

        seen.put(bb, true);
        ordered.add(bb);

        for (BBlock succ : bb.GetSucc()) {
            collectBlocks(succ, ordered, seen);
        }
    }

    private void printRuntimeDecls(PrintWriter writer) {
        //Runtime functions are provided by mini_runtime.c
        writer.println("declare i8* @malloc(i64)");
        writer.println("declare void @free(i8*)");
        writer.println("declare void @printInt(i64)");
        writer.println("declare void @printlnInt(i64)");
        writer.println("declare i64 @readInt()");
    }

    //For M5
    public List<Instruction> getGlobalInstructions() {
        return Collections.unmodifiableList(this.globalI);
    }

    public List<Function> getFunctions() {
        return Collections.unmodifiableList(this.funcOrder);
    }

    public BBlock getFunctionEntry(Function function) {
        return this.funcMap.get(function.naming());
    }

    public List<BBlock> getFunctionBlocks(Function function) {
        return Collections.unmodifiableList(collectBlocks(getFunctionEntry(function)));
    }
}

package llvm;

import ast.ScopeList;
import ast.Type;
import llvm.operand.RegisterOperand;
import llvm.type.StructType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class TC {
    //These tables are carried through lowering so expressions can find types and slots
    public ScopeList sl;                                    //symbol table
    public HashMap<String, HashMap<String, Type>> st;       //struct table (ast)
    public HashMap<String, List<Type>> fs;                  //function state

    public HashMap<String, RegisterOperand> ss;             //stack slot table
    public HashMap<String, StructType> lst;                 //L(lvm) struct table
    public HashMap<String, Type> vt;                        //variable typing
    public Type rt;                                         //return type

    public boolean ur;                                      //using registers
    public HashSet<String> regVars;                         //SSA register variables

    public boolean sscp;
    public boolean uce;

    public TC(ScopeList sl, HashMap<String, HashMap<String, Type>> st,
              HashMap<String, List<Type>> fs, CFGArgs args) {
        this.sl = sl;
        this.st = st;
        this.fs = fs;
        this.ss = new HashMap<>();
        this.lst = new HashMap<>();
        this.vt = new HashMap<>();

        this.ur = args.useRegs;
        this.regVars = new HashSet<>();

        //M4 Stuff
        this.sscp = args.sscp;
        this.uce = args.uce;
    }
}

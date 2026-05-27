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
    public ScopeList sl;
    public HashMap<String, HashMap<String, Type>> st;
    public HashMap<String, List<Type>> fs;
    public HashMap<String, RegisterOperand> ss;
    public HashMap<String, StructType> lst;
    public HashMap<String, Type> vt;
    public Type rt;
    public boolean ur;
    public HashSet<String> regVars;

    public TC(ScopeList sl, HashMap<String, HashMap<String, Type>> st,
              HashMap<String, List<Type>> fs, boolean ur) {
        this.sl = sl;
        this.st = st;
        this.fs = fs;
        this.ss = new HashMap<>();
        this.lst = new HashMap<>();
        this.vt = new HashMap<>();

        this.ur = ur;
        this.regVars = new HashSet<>();
    }
}

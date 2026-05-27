package llvm;


import llvm.instruction.Instruction;
import llvm.instruction.CondBrInstruction;
import llvm.instruction.RetInstruction;
import llvm.instruction.VoidRetInstruction;
import llvm.instruction.brInstruction;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BBlock {
    static int labelNum = 0; //For naming

    //private members
    private List<BBlock> Preds;
    private List<BBlock> Succ;
    private String label;
    private List<Instruction> body;
    private Map<String, Operand> cv; //Current values
    public TC tc;


    public BBlock() {
        this.label = labeling(labelNum++);
        this.Preds = new ArrayList<>();
        this.Succ = new ArrayList<>();
        this.body = new ArrayList<>();
        this.cv = new HashMap<>();
    }

    public BBlock(TC tc) {
        this();
        this.tc = tc;
    }

    @Override
    public String toString() {
        //Print the label and every instruction inside this block
        StringBuilder result = new StringBuilder();

        result.append(this.label);
        result.append(":");
        result.append("\n");

        for (Instruction i : body) {
            result.append("\t");
            result.append(i.toString());
            result.append("\n");
        }

        return result.toString();
    }

    //For naming each block respectively
    private String labeling(int n) {
        StringBuilder result = new StringBuilder();

        result.append("LU");
        result.append(n);

        return result.toString();
    }

    //Access Methods
    public List<BBlock> GetPreds() {
        return this.Preds;
    }

    public List<BBlock> GetSucc() {
        return this.Succ;
    }

    public String naming() {
        return this.label;
    }

    public List<Instruction> getBody() {
        return this.body;
    }

    public boolean isTerminated() {
        //A terminated block cannot accept more fall-through instructions
        if (this.body.isEmpty()) {
            return false;
        }

        Instruction last = this.body.getLast();
        return last instanceof RetInstruction
                || last instanceof VoidRetInstruction
                || last instanceof brInstruction
                || last instanceof CondBrInstruction;
    }

    //Mutation Methods
    public void addPred(BBlock var) {
        //Add an incoming edge
        this.Preds.add(var);
        return;
    }

    public void addSucc(BBlock var) {
        //Add an outgoing edge and share type context if needed
        if (var.tc == null) {
            var.tc = this.tc;
        }
        this.Succ.add(var);
        return;
    }

    // Note: this assumes the instr will not require branching
    public void addBody(Instruction var) {
        this.body.add(var);
    }

    //Helper functions for variables in SSA
    public void writeVar(String name, Operand val) {
        this.cv.put(name, val);
    }

    public RegisterOperand readVar(String name){
        return (RegisterOperand)(this.cv.get(name));
    }

}

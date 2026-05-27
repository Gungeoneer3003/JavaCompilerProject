package llvm;


import llvm.instruction.*;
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

    //Note: still need to add loops and check if sealed
    public Operand readVar(String name){
        Operand var = this.cv.get(name);

        if(var != null)
            return var;

        if(this.Preds.size() == 1) {
            Operand inheritance = this.Preds.get(0).readVar(name);
            this.cv.put(name, inheritance);
            return inheritance;
        }

        //Handle phi instructions
        if(this.Preds.size() > 1) {
            List<Operand> inc = new ArrayList<>(); //Incoming variables

            //Get every definition for the desired var
            for(BBlock pred : this.Preds)
                inc.add(pred.readVar(name));

            //Get the first to check uniqueness
            Operand firstVal = inc.get(0);
            boolean similar = true;

            for(Operand op : inc) {
                //Short circuit operator to check
                if (op == null || !op.toString().equals(firstVal.toString())) {
                    similar = false; //There was one that was not the same as the first
                    break;
                }
            }

            if (similar) {
                this.cv.put(name, firstVal);
                return firstVal;
            }

            //The phi is not trivial at this point, so more work is necessary
            //There has to be a phi instruction
            RegisterOperand res = new RegisterOperand();
            res.t = this.tc.vt.get(name).translate();

            PhiInstruction phi = new PhiInstruction();
            phi.res = res;
            phi.t = res.t;

            //Fill up the phi instruction with the necessary values
            for(int i = 0; i < this.Preds.size(); i++)
                phi.add(inc.get(i), this.Preds.get(i).naming());

            this.addPhi(phi);

            this.cv.put(name, res);
            return res;
        }


        //There was nowhere to look
        return null;
    }

    public void addPhi(PhiInstruction phi) {
        int c = 0;

        //Keep looking for where to put the next phi near the top
        while (c < body.size() && body.get(c) instanceof PhiInstruction)
            c++;

        body.add(c, phi);
    }

}

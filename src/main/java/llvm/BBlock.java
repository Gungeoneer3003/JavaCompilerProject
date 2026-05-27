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

    public boolean sealed;
    public Map<String, PhiInstruction> incompletePhis;


    public BBlock() {
        this.label = labeling(labelNum++);
        this.Preds = new ArrayList<>();
        this.Succ = new ArrayList<>();
        this.body = new ArrayList<>();
        this.cv = new HashMap<>();
        this.sealed = false;
        this.incompletePhis = new HashMap<>();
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

        if (!sealed) {
            RegisterOperand res = new RegisterOperand();
            res.t = tc.vt.get(name).translate();

            //Make an incomplete phi
            PhiInstruction phi = new PhiInstruction();
            phi.res = res;
            phi.t = res.t;

            //Add the phi to the block
            addPhi(phi);
            incompletePhis.put(name, phi);
            cv.put(name, res);

            return res;
        }

        if(this.Preds.size() == 1) {
            Operand inheritance = this.Preds.get(0).readVar(name);
            this.cv.put(name, inheritance);
            return inheritance;
        }

        //Handle phi instructions
        //This would be a sealed block in this case
        if(this.Preds.size() > 1) {
            RegisterOperand res = new RegisterOperand();
            res.t = this.tc.vt.get(name).translate();

            PhiInstruction phi = new PhiInstruction();
            phi.res = res;
            phi.t = res.t;

            //Add these where needed
            this.addPhi(phi);
            this.cv.put(name, res);

            for (BBlock pred : this.Preds) {
                Operand inc = pred.readVar(name);
                phi.add(inc, pred.naming());
            }

            return removeTrivPhi(name, phi);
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

    public void seal() {
        this.sealed = true;

        //We can finally go through each phi!
        for (String name : incompletePhis.keySet()) {
            PhiInstruction phi = incompletePhis.get(name);

            //Add each value of the variable to the phi instr
            for (BBlock pred : this.Preds) {
                Operand value = pred.readVar(name);
                phi.add(value, pred.naming());
            }

            removeTrivPhi(name, phi);
        }

        incompletePhis.clear();
    }

    public boolean isSealed() {
        return this.sealed;
    }

    public Operand removeTrivPhi(String name, PhiInstruction phi) {
        Operand rep = phi.trivReplace();

        if (rep == null)
            return phi.res;

        Operand current = cv.get(name);

        body.remove(phi);
        phi.res.replaceWith(rep);

        if(current == phi.res)
            cv.put(name, rep);

        return rep;
    }
}

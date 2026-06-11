package llvm.operand;

import llvm.instruction.Instruction;
import llvm.type.Type;

import java.util.ArrayList;
import java.util.List;

public class RegisterOperand
extends AbstractOperand {
    static int regNum = 0; //For allocating registers (pretend there's infinite)

    public RegisterOperand() {
        //Make a fresh temporary by default
        this.name = "%r" + regNum;
        regNum++;

    }

    public String name;
    private Instruction def;
    private List<Instruction> usages = new ArrayList<>();
    private Operand replacement;

    public void replaceWith(Operand replacement) {
        this.replacement = replacement;
    }

    public Operand resolve() {
        if (this.replacement instanceof RegisterOperand reg) {
            return reg.resolve();
        }

        if (this.replacement != null) {
            return this.replacement;
        }

        return this;
    }

    public RegisterOperand resolveRegister() {
        Operand resolved = resolve();

        if (resolved instanceof RegisterOperand reg) {
            return reg;
        }

        return null;
    }

    @Override
    public Type getType() {
        if (this.replacement != null) {
            return this.replacement.getType();
        }

        return super.getType();
    }

    @Override
    public String toString() {
        if (this.replacement != null) {
            return this.replacement.toString();
        }

        return this.name;
    }


    //M4 Methods
    public void setDef(Instruction i) { this.def = i; }
    public Instruction getDef() { return this.def; }

    public void addUsage(Instruction i) { this.usages.add(i); }
    public List<Instruction> getUsages() { return this.usages; }

    //This should be for a case where the register is no longer used
    public void clearOut() {
        this.def = null;
        this.usages.clear();
    }
}

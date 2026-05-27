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
        this.name = "%u" + regNum;
        regNum++;

    }

    public String name;
    Instruction def;
    List<Instruction> usages = new ArrayList<>();
    private Operand replacement;

    public void replaceWith(Operand replacement) {
        this.replacement = replacement;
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
}

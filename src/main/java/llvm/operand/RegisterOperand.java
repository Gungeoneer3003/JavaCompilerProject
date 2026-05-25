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

    @Override
    public String toString() {
        return this.name;
    }
}

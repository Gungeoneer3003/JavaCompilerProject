package arm;

import llvm.instruction.AbstractInstruction;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

//ARM-only copy used after phi lowering
public class ArmCopyInstr extends AbstractInstruction {
    public RegisterOperand res;
    public Operand value;

    public ArmCopyInstr(RegisterOperand res, Operand value) {
        this.res = res;
        this.value = value;
    }
}

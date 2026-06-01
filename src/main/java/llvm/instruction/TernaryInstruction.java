package llvm.instruction;

// This only applies for bitcast, trunc, and zext

import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.Type;

public class TernaryInstruction
extends AbstractInstruction {
    public RegisterOperand res;
    public InstrTag op;
    public Type left;
    public Operand val;
    public Type right;

    @Override
    public boolean isPure() {
        return true;
    }

    @Override
    public String toString() {
        if (this.op == InstrTag.BITCAST) {
            return this.res + " = bitcast " + this.left + " " + this.val + " to " + this.right;
        }

        return this.res + " = " + this.op.toString().toLowerCase() + " "
                + this.left + " " + this.val + " to " + this.right;
    }
}

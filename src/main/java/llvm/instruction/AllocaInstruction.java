package llvm.instruction;

import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.Type;

public class AllocaInstruction
extends AbstractInstruction {
    public RegisterOperand res;
    public Type t;

    @Override
    public String toString() {
        //Reserve a stack slot for a local or parameter copy
        return this.res + " = alloca " + this.t;
    }

    @Override
    public boolean isPure() {
        return true;
    }}

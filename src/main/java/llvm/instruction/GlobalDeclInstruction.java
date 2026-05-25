package llvm.instruction;

import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

public class GlobalDeclInstruction
extends AbstractInstruction {
    public RegisterOperand var;
    public Operand initialVal;
    public boolean common;
    public boolean constant;
    public int alignment;

    @Override
    public String toString() {
        //Globals need their symbol, storage kind, initial value, and alignment
        StringBuilder sb = new StringBuilder();

        sb.append("@").append(this.var.name).append(" = ");

        if (this.common) {
            sb.append("common ");
        }

        if (this.constant) {
            sb.append("constant ");
        } else {
            sb.append("global ");
        }

        sb.append(this.var.t.toString());

        if (this.initialVal != null) {
            sb.append(" ").append(this.initialVal.toString());
        }

        if (alignment > 0) {
            sb.append(", align ").append(alignment);
        }

        return sb.toString();
    }
}

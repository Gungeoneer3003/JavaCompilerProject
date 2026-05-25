package llvm.operand;

import llvm.type.Type;

public class AbstractOperand
implements Operand {
    public Type t;

    @Override
    public Type getType() {
        return this.t;
    }
}

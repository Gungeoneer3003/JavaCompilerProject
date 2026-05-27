package llvm.instruction;

import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.Type;

import java.util.*;

public class PhiInstruction
extends AbstractInstruction {
    public RegisterOperand res;
    public Type t;
    List<Pair<Operand, String>> pairs = new ArrayList<>();
    int pairCount = 0;

    public void add(Operand value, String label) {
        this.pairs.add(new Pair<>(value, label));
        pairCount++;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append(res);
        sb.append(" = phi ");
        sb.append(t);
        sb.append(" ");

        for(int i = 0; i < pairCount; i++) {
            if (i > 0)
                sb.append(", ");

            Pair<Operand, String> p = pairs.get(i);
            sb.append(p);
        }

        return sb.toString();
    }
}

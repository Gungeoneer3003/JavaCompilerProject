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

    @Override
    public boolean isPure() {
        return true;
    }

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

    public Operand trivReplace() {
        Operand replace = null;

        for (Pair<Operand, String> pair : pairs) {
            Operand val = pair.first();

            String resName = res.toString();
            String valName = val.toString();

            //If they're the same obj, then it shouldn't change anything
            if (val == res)
                continue;

            //There's something that can be replaced
            if (replace == null)
                replace = val;
            else if (!replace.toString().equals(valName))
                return null; //error-ish
        }

        return replace;
    }

    //Need this for InstUtil
    public List<Pair<Operand, String>> getPairs() {
        return this.pairs;
    }

    //I have records, so I need this to replace a pair val
    public void replacePairValue(int index, Operand value) {
        Pair<Operand, String> old = this.pairs.get(index);

        this.pairs.set(index, new Pair<>(value, old.second()));
    }

}

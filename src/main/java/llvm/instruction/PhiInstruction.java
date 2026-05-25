package llvm.instruction;

import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.Type;

import java.util.*;

public class PhiInstruction
extends AbstractInstruction {
    RegisterOperand res;
    Type t;
    List<Pair<Operand, String>> pairs = new ArrayList<>();

    void add(Operand value, String label) {
        this.pairs.add(new Pair<>(value, label));
    }
}

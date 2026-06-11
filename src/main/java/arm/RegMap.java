package arm;

import llvm.operand.RegisterOperand;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

//Maps virtual regs to ARM regs and tracks values that use stack slots
public class RegMap {
    private final Map<String, String> registers = new HashMap<>();
    private final Set<String> spilled = new HashSet<>();

    //Record a successful graph-coloring decision
    public void assign(String virtualRegister, String physicalRegister) {
        registers.put(virtualRegister, physicalRegister);
    }

    //Record a virtual register that could not be colored
    public void spill(String virtualRegister) {
        spilled.add(virtualRegister);
    }

    //Look up the physical register for a virtual register object
    public String physical(RegisterOperand register) {
        return physical(register.name);
    }

    //Look up the physical register for a virtual register name
    public String physical(String virtualRegister) {
        return registers.get(virtualRegister);
    }

    //Check whether a virtual register has a real register assignment
    public boolean isAllocated(RegisterOperand register) {
        return physical(register) != null;
    }

    //Treat unassigned values as stack-resident
    public boolean isSpilled(String virtualRegister) {
        return spilled.contains(virtualRegister) || !registers.containsKey(virtualRegister);
    }

    //Expose final assignments for prologue and debugging decisions
    public Map<String, String> assignments() {
        return Collections.unmodifiableMap(registers);
    }
}

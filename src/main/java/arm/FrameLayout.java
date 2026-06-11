package arm;

import llvm.instruction.AllocaInstruction;
import llvm.instruction.BinaryInstruction;
import llvm.instruction.PhiInstruction;
import llvm.instruction.TernaryInstruction;
import llvm.instruction.callInstruction;
import llvm.instruction.gepInstruction;
import llvm.instruction.Instruction;
import llvm.instruction.loadInstruction;
import llvm.operand.RegisterOperand;

import ast.Declaration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

//Basically set up the stack frame for a single function
public class FrameLayout {
    private final TypeLayout typeLayout;
    private final Map<String, Integer> stackSlots = new HashMap<>(); //Reg to offset
    private final Map<String, Boolean> addressSlots = new HashMap<>(); //Is the register an alloca slot?
    private int frameSize = 0;

    public FrameLayout(TypeLayout typeLayout) {
        this.typeLayout = typeLayout;
    }

    //Inspect each instr and allocate stack space for every res that might need storage
    public void scan(List<Instruction> instructions) {
        scan(instructions, new RegMap());
    }

    public void scan(List<Instruction> instructions, RegMap allocation) {
        for (Instruction instruction : instructions) {
            switch (instruction) {
                case AllocaInstruction alloca -> allocate(alloca.res, typeLayout.sizeOf(alloca.t), true, allocation);
                case BinaryInstruction binary -> allocate(binary.res, 8, false, allocation);
                case loadInstruction load -> allocate(load.res, 8, false, allocation);
                case gepInstruction gep -> allocate(gep.res, 8, false, allocation);
                case TernaryInstruction ternary -> allocate(ternary.res, 8, false, allocation);
                //Phi should normally be gone after out-of-SSA
                case PhiInstruction phi -> allocate(phi.res, 8, false, allocation);
                case callInstruction call when call.res != null -> allocate(call.res, 8, false, allocation);
                case ArmCopyInstr copy -> allocate(copy.res, 8, false, allocation);
                default -> {
                    //Not an instr that needs allocation
                }
            }
        }
    }

    private int align(int value, int alignment) {
        return ((value + alignment - 1) / alignment) * alignment;
    }

    //These are a whole lot of small methods that should be helpful for the scanning and allocation
    public void addParameters(List<Declaration> params) {
        addParameters(params, new RegMap());
    }

    public void addParameters(List<Declaration> params, RegMap allocation) {
        for (Declaration param : params) {
            String name = "%" + param.naming();

            if (allocation.physical(name) == null)
                allocateName(name, 8, false);
        }
    }

    public int frameSize() {
        return align(frameSize, 16);
    }

    public boolean hasStackSlot(RegisterOperand register) {
        return stackSlots.containsKey(register.name);
    }

    public int stackOffset(RegisterOperand register) {
        return stackSlots.get(register.name);
    }

    public int stackOffset(String name) {
        return stackSlots.get(name);
    }

    public boolean isAddressSlot(RegisterOperand register) {
        return addressSlots.getOrDefault(register.name, false);
    }

    //There's some instr that doesn't have a res, so check that first
    private void allocate(RegisterOperand reg, int bytes, boolean addressSlot) {
        allocate(reg, bytes, addressSlot, new RegMap());
    }

    private void allocate(RegisterOperand reg, int bytes, boolean addressSlot, RegMap allocation) {
        if (reg == null)
            return;

        if (!addressSlot && allocation.physical(reg) != null)
            return;

        allocateName(reg.name, bytes, addressSlot);
    }

    //Give a register a name
    //Note: Need to check the naming so that there's not multiple alloc's
    private void allocateName(String name, int bytes, boolean addressSlot) {
        if (stackSlots.containsKey(name))
            return;

        frameSize += align(bytes, 8);
        stackSlots.put(name, -frameSize);
        addressSlots.put(name, addressSlot);
    }

}

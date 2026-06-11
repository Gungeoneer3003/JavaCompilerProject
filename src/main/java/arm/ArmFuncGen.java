package arm;

import ast.Function;
import llvm.BBlock;
import llvm.CFG;
import llvm.instruction.AllocaInstruction;
import llvm.instruction.BinaryInstruction;
import llvm.instruction.CondBrInstruction;
import llvm.instruction.BopTag;
import llvm.instruction.Instruction;
import llvm.instruction.TernaryInstruction;
import llvm.instruction.RetInstruction;
import llvm.instruction.VoidRetInstruction;
import llvm.instruction.brInstruction;
import llvm.instruction.callInstruction;
import llvm.instruction.gepInstruction;
import llvm.instruction.loadInstruction;
import llvm.instruction.storeInstruction;
import llvm.operand.LiteralOperand;
import llvm.operand.NullOperand;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class ArmFuncGen {
    private static final int ARG_REG_COUNT = 8;
    private static final String RETURN_REG = "x0";
    private static final String LEFT_TMP = "x16";
    private static final String RIGHT_TMP = "x17";

    private final PrintWriter writer;
    private final CFG cfg;
    private final Function function;
    private final TypeLayout typeLayout;
    private final FrameLayout frameLayout;
    private final boolean allocateRegisters;
    private RegMap allocation = new RegMap();
    private List<String> savedCalleeRegs = List.of();

    public ArmFuncGen(PrintWriter writer, CFG cfg, Function function, TypeLayout typeLayout) {
        this(writer, cfg, function, typeLayout, true);
    }

    public ArmFuncGen(PrintWriter writer, CFG cfg, Function function, TypeLayout typeLayout, boolean allocateRegisters) {
        this.writer = writer;
        this.cfg = cfg;
        this.function = function;
        this.typeLayout = typeLayout;
        this.frameLayout = new FrameLayout(typeLayout);
        this.allocateRegisters = allocateRegisters;
    }

    //Generate a function by collecting the blocks, adding the necessary bits, and then lowering to arm
    //Functions are made global through this
    //Note: the last thing is just printing a .size
    public void gen() {
        List<BBlock> blocks = cfg.getFunctionBlocks(function);
        //Lower phi nodes before planning stack slots
        LeaveSSA.run(blocks);
        if (allocateRegisters)
            allocation = new RegAlloc().allocate(blocks, function.gatherParams());
        savedCalleeRegs = savedCalleeRegs();
        frameLayout.addParameters(function.gatherParams(), allocation);
        frameLayout.scan(allInstructions(blocks), allocation);

        writer.println("\t.align 2");
        writer.println("\t.global " + function.naming());
        writer.println("\t.type " + function.naming() + ", %function");
        writer.println(function.naming() + ":");

        genPrologue();
        genParameterStores();

        //Translate each block in the func
        for (BBlock block : blocks) {
            genBlock(block);
        }

        genEpilogue();
        writer.println("\t.size " + function.naming() + ", .-" + function.naming());
    }

    //Need to take care of the stack pointer, so do that at the beginning of the fun
    private void genPrologue() {
        writer.println("\tstp x29, x30, [sp, #-16]!");
        saveCalleeRegs();
        writer.println("\tmov x29, sp");

        if (frameLayout.frameSize() > 0) {
            writer.println("\tsub sp, sp, #" + frameLayout.frameSize());
        }
    }

    //Go through each instr in the block and translate it
    private void genBlock(BBlock block) {
        writer.println("." + block.naming() + ":");

        for (Instruction instruction : block.getBody()) {
            genInstr(instruction);
        }
    }

    //Just like before, kinda visit each instr class
    //If it's possible to generate an instruction off of it, then do so
    private void genInstr(Instruction instruction) {
        switch (instruction) {
            case AllocaInstruction alloca -> {
                //This is one of the weirder cases, so add a comment here to check later
                writer.println("\t//stack slot " + naming(alloca.res) + " at [x29, #" + frameLayout.stackOffset(alloca.res) + "]");
            }
            case BinaryInstruction binary -> genBinary(binary);
            case loadInstruction load -> genLoad(load);
            case storeInstruction store -> genStore(store);
            case gepInstruction gep -> genGep(gep);
            case TernaryInstruction ternary -> genTernary(ternary);
            case callInstruction call -> genCall(call);
            case ArmCopyInstr copy -> genCopy(copy);
            case CondBrInstruction branch -> {
                //Non-zero is true, so compare the condition scratch reg with zero
                loadOperand(branch.cond, LEFT_TMP);
                writer.println("\tcmp " + LEFT_TMP + ", #0");
                writer.println("\tb.ne ." + branch.iftrue.naming());
                writer.println("\tb ." + branch.iffalse.naming());
            }
            case brInstruction branch -> writer.println("\tb ." + branch.dest.naming());
            case RetInstruction ret -> {
                loadOperand(ret.val, RETURN_REG); //Need to put the return in x0
                writer.println("\tb " + epilogueLabel());
            }
            case VoidRetInstruction ignored -> writer.println("\tb " + epilogueLabel());
            default -> writer.println("\t// unsupported ARM lowering for " + instruction.getClass().getSimpleName());
        }
    }

    private void genParameterStores() {
        List<ast.Declaration> params = function.gatherParams();

        //Store ABI arg regs into virtual register stack slots
        for (int i = 0; i < params.size() && i < ARG_REG_COUNT; i++) {
            String paramName = "%" + params.get(i).naming();
            String physical = allocation.physical(paramName);

            if (physical != null)
                moveRegister(physical, argReg(i));
            else
                storeFrame(argReg(i), frameLayout.stackOffset(paramName));
        }


        //Unsupported for now: parameters after the first 8 arrive from the caller stack
        if (params.size() > ARG_REG_COUNT)
            throw new IllegalStateException("ARM backend only supports up to 8 parameters for now");
    }

    private void genBinary(BinaryInstruction binary) {
        //Use fixed scratch regs instead of doing register allocation
        loadOperand(binary.left, LEFT_TMP);
        loadOperand(binary.right, RIGHT_TMP);

        if (binary.op.isComp()) {
            writer.println("\tcmp " + LEFT_TMP + ", " + RIGHT_TMP);
            writer.println("\tcset " + LEFT_TMP + ", " + condition(binary.op));
        }
        else {
            //Arithmetic/boolean integer operations map directly to ARM ops
            switch (binary.op) {
                case ADD -> writer.println("\tadd " + LEFT_TMP + ", " + LEFT_TMP + ", " + RIGHT_TMP);
                case SUB -> writer.println("\tsub " + LEFT_TMP + ", " + LEFT_TMP + ", " + RIGHT_TMP);
                case MUL -> writer.println("\tmul " + LEFT_TMP + ", " + LEFT_TMP + ", " + RIGHT_TMP);
                case SDIV -> writer.println("\tsdiv " + LEFT_TMP + ", " + LEFT_TMP + ", " + RIGHT_TMP);
                case AND -> writer.println("\tand " + LEFT_TMP + ", " + LEFT_TMP + ", " + RIGHT_TMP);
                case OR -> writer.println("\torr " + LEFT_TMP + ", " + LEFT_TMP + ", " + RIGHT_TMP);
                case XOR -> writer.println("\teor " + LEFT_TMP + ", " + LEFT_TMP + ", " + RIGHT_TMP);
                default -> throw new IllegalStateException("unexpected comparison op");
            }
        }

        storeRegister(LEFT_TMP, binary.res);
    }

    private void genLoad(loadInstruction load) {
        loadAddress(load.op, LEFT_TMP);
        loadMemory(RIGHT_TMP, LEFT_TMP, typeLayout.sizeOf(load.t.getBase()));
        storeRegister(RIGHT_TMP, load.res);
    }

    private void genStore(storeInstruction store) {
        loadOperand(store.left, RIGHT_TMP);
        loadAddress(store.right, LEFT_TMP);
        storeMemory(RIGHT_TMP, LEFT_TMP, typeLayout.sizeOf(store.leftType));
    }

    private void genGep(gepInstruction gep) {
        loadOperand(gep.value, LEFT_TMP);

        int offset = typeLayout.fieldOffset(gep.st, gep.index);
        if (offset != 0) {
            writer.println("\tadd " + LEFT_TMP + ", " + LEFT_TMP + ", #" + offset);
        }

        storeRegister(LEFT_TMP, gep.res);
    }

    private void genTernary(TernaryInstruction ternary) {
        loadOperand(ternary.val, LEFT_TMP);
        storeRegister(LEFT_TMP, ternary.res);
    }

    private void genCopy(ArmCopyInstr copy) {
        //Copies become a scratch load and a spill to the target
        loadOperand(copy.value, LEFT_TMP);
        storeRegister(LEFT_TMP, copy.res);
    }

    private void genCall(callInstruction call) {
        for (int i = 0; i < call.args.size() && i < ARG_REG_COUNT; i++)
            loadOperand(call.args.get(i), argReg(i));

        //Unsupported for now: arguments after the first 8 must be passed on the caller stack
        if (call.args.size() > ARG_REG_COUNT)
            throw new IllegalStateException("ARM backend only supports up to 8 call arguments for now");

        //Branch-with-link calls the function and saves the return address in x30
        writer.println("\tbl " + call.functionName);

        //Non-void calls
        if (call.res != null)
            storeRegister(RETURN_REG, call.res);
    }

    private void genEpilogue() {
        //Undo the frame alloc, then restore the call frame + ret, then return
        writer.println(epilogueLabel() + ":");

        if (frameLayout.frameSize() > 0)
            writer.println("\tadd sp, sp, #" + frameLayout.frameSize());

        restoreCalleeRegs();
        writer.println("\tldp x29, x30, [sp], #16");
        writer.println("\tret");
    }

    private void saveCalleeRegs() {
        for (int i = 0; i < savedCalleeRegs.size(); i += 2)
            writer.println("\tstp " + savedCalleeRegs.get(i) + ", " + savedCalleeRegs.get(i + 1) + ", [sp, #-16]!");
    }

    private void restoreCalleeRegs() {
        for (int i = savedCalleeRegs.size() - 2; i >= 0; i -= 2)
            writer.println("\tldp " + savedCalleeRegs.get(i) + ", " + savedCalleeRegs.get(i + 1) + ", [sp], #16");
    }

    private String epilogueLabel() {
        return "." + function.naming() + "_return";
    }

    private String argReg(int index) {
        return "x" + index;
    }

    //Need to get a flat list of the instr for a func for scanning
    private List<Instruction> allInstructions(List<BBlock> blocks) {
        List<Instruction> instructions = new ArrayList<>();

        for (BBlock block : blocks)
            instructions.addAll(block.getBody());

        return instructions;
    }

    private List<String> savedCalleeRegs() {
        List<String> regs = allocation.assignments().values().stream()
                .filter(this::isCalleeSaved)
                .distinct()
                .sorted(Comparator.comparingInt(this::registerNumber))
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));

        if (regs.size() % 2 != 0)
            regs.add(extraCalleeReg(regs));

        return regs;
    }

    private boolean isCalleeSaved(String reg) {
        int number = registerNumber(reg);
        return number >= 19 && number <= 28;
    }

    private int registerNumber(String reg) {
        return Integer.parseInt(reg.substring(1));
    }

    private String extraCalleeReg(List<String> regs) {
        for (int i = 19; i <= 28; i++) {
            String reg = "x" + i;

            if (!regs.contains(reg))
                return reg;
        }

        return "x28";
    }

    private void loadOperand(Operand op, String target) {
        if (op instanceof RegisterOperand register) {
            Operand resolved = register.resolve();

            //Optimizations can replace one register with another operand
            if (resolved != register) {
                loadOperand(resolved, target);
                return;
            }

            loadRegister(register, target);
        }
        else if (op instanceof LiteralOperand literal) {
            loadImmediate(target, literal.value);
        }
        else if (op instanceof NullOperand) {
            writer.println("\tmov " + target + ", #0");
        }
        else {
            throw new IllegalStateException("unsupported operand " + op.getClass().getSimpleName());
        }
    }

    private void loadImmediate(String target, long value) {
        if (value == 0) {
            writer.println("\tmov " + target + ", #0");
            return;
        }

        writer.println("\tmovz " + target + ", #" + (value & 0xffff));
        for (int shift = 16; shift < 64; shift += 16) {
            long chunk = (value >>> shift) & 0xffff;
            if (chunk != 0)
                writer.println("\tmovk " + target + ", #" + chunk + ", lsl #" + shift);
        }
    }

    private void loadRegister(RegisterOperand register, String target) {
        //Is the target global?
        if (register.name.startsWith("@")) {
            loadGlobalAddress(register.name, target);
            writer.println("\tldr " + target + ", [" + target + "]");
            return;
        }

        String physical = allocation.physical(register);
        if (physical != null) {
            moveRegister(target, physical);
            return;
        }

        if (!frameLayout.hasStackSlot(register))
            throw new IllegalStateException("missing stack slot for " + register.name);

        //What happens next depends on if there's an address or not
        if (frameLayout.isAddressSlot(register))
            loadFrameAddress(target, frameLayout.stackOffset(register));
        else
            loadFrame(target, frameLayout.stackOffset(register));
    }

    //Load the address as opposed to the value
    private void loadAddress(RegisterOperand register, String target) {
        Operand resolved = register.resolve();

        //Address operands can also be replaced by optimizations
        if (resolved instanceof RegisterOperand resolvedRegister && resolvedRegister != register) {
            loadAddress(resolvedRegister, target);
            return;
        }

        if (register.name.startsWith("@")) {
            loadGlobalAddress(register.name, target);
            return;
        }

        String physical = allocation.physical(register);
        if (physical != null) {
            moveRegister(target, physical);
            return;
        }

        if (!frameLayout.hasStackSlot(register))
            throw new IllegalStateException("missing stack slot for " + register.name);

        //Just like before need to see if the address is available
        if (frameLayout.isAddressSlot(register))
            loadFrameAddress(target, frameLayout.stackOffset(register));
        else
            loadFrame(target, frameLayout.stackOffset(register));

    }

    private void storeRegister(String source, RegisterOperand target) {
        String physical = allocation.physical(target);
        if (physical != null) {
            moveRegister(physical, source);
            return;
        }

        if (!frameLayout.hasStackSlot(target))
            throw new IllegalStateException("missing stack slot for " + target.name);

        storeFrame(source, frameLayout.stackOffset(target));
    }

    private void moveRegister(String target, String source) {
        if (!target.equals(source))
            writer.println("\tmov " + target + ", " + source);
    }

    //ARM64 needs to materialize the address first through adrp for globals
    private void loadGlobalAddress(String name, String target) {
        String symbol = name.substring(1);
        writer.println("\tadrp " + target + ", " + symbol);
        writer.println("\tadd " + target + ", " + target + ", :lo12:" + symbol);
    }

    private void loadFrame(String target, int offset) {
        loadFrameAddress(target, offset);
        writer.println("\tldr " + target + ", [" + target + "]");
    }

    private void storeFrame(String source, int offset) {
        String addressTmp = source.equals(RIGHT_TMP) ? LEFT_TMP : RIGHT_TMP;
        loadFrameAddress(addressTmp, offset);
        writer.println("\tstr " + source + ", [" + addressTmp + "]");
    }

    private void loadFrameAddress(String target, int offset) {
        if (offset < 0)
            writer.println("\tsub " + target + ", x29, #" + (-offset));
        else
            writer.println("\tadd " + target + ", x29, #" + offset);
    }

    private void loadMemory(String target, String address, int bytes) {
        //Loads use x registers because Mini values currently live in 8 byte slots
        switch (bytes) {
            case 1 -> writer.println("\tldrb " + target.replace("x", "w") + ", [" + address + "]");
            case 4 -> writer.println("\tldr " + target.replace("x", "w") + ", [" + address + "]");
            case 8 -> writer.println("\tldr " + target + ", [" + address + "]");
            default -> throw new IllegalStateException("unsupported load size " + bytes);
        }
    }

    private void storeMemory(String source, String address, int bytes) {
        //Stores match the size selected by TypeLayout
        switch (bytes) {
            case 1 -> writer.println("\tstrb " + source.replace("x", "w") + ", [" + address + "]");
            case 4 -> writer.println("\tstr " + source.replace("x", "w") + ", [" + address + "]");
            case 8 -> writer.println("\tstr " + source + ", [" + address + "]");
            default -> throw new IllegalStateException("unsupported store size " + bytes);
        }
    }

    //Translate the condition based on what the bop tag is
    private String condition(BopTag op) {
        return switch (op) {
            case EQ -> "eq";
            case NE -> "ne";
            case SGT -> "gt";
            case SGE -> "ge";
            case SLT -> "lt";
            case SLE -> "le";
            default -> throw new IllegalArgumentException("not a comparison");
        };
    }

    //Formats operands for debug comments, but currently unused by the ARM lowering path
    private String operandName(Operand operand) {
        if (operand instanceof RegisterOperand register) {
            return naming(register);
        }

        if (operand instanceof LiteralOperand literal) {
            return Integer.toString(literal.value);
        }

        if (operand instanceof NullOperand) {
            return "null";
        }

        return operand.getClass().getSimpleName();
    }

    private String naming(RegisterOperand register) {
        return register.name;
    }
}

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
import java.util.List;


public class ArmFuncGen {
    private final PrintWriter writer;
    private final CFG cfg;
    private final Function function;
    private final TypeLayout typeLayout;
    private final FrameLayout frameLayout;

    public ArmFuncGen(PrintWriter writer, CFG cfg, Function function, TypeLayout typeLayout) {
        this.writer = writer;
        this.cfg = cfg;
        this.function = function;
        this.typeLayout = typeLayout;
        this.frameLayout = new FrameLayout(typeLayout);
    }

    //Generate a function by collecting the blocks, adding the necessary bits, and then lowering to arm
    //Functions are made global through this
    //Note: the last thing is just printing a .size
    public void gen() {
        List<BBlock> blocks = cfg.getFunctionBlocks(function);
        //Lower phi nodes before planning stack slots
        LeaveSSA.run(blocks);
        frameLayout.addParameters(function.gatherParams());
        frameLayout.scan(allInstructions(blocks));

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

        writer.println("\t.size " + function.naming() + ", .-" + function.naming());
    }

    //Need to take care of the stack pointer, so do that at the beginning of the fun
    private void genPrologue() {
        writer.println("\tstp x29, x30, [sp, #-16]!");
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
                //Non-zero is true, but we need an operand for that, so let's do a comparison with x9
                loadOperand(branch.cond, "x9");
                writer.println("\tcmp x9, #0");
                writer.println("\tb.ne ." + branch.iftrue.naming());
                writer.println("\tb ." + branch.iffalse.naming());
            }
            case brInstruction branch -> writer.println("\tb ." + branch.dest.naming());
            case RetInstruction ret -> {
                loadOperand(ret.val, "x0"); //Need to put the return in x0
                genEpilogue();
            }
            case VoidRetInstruction ignored -> genEpilogue();
            default -> writer.println("\t// unsupported ARM lowering for " + instruction.getClass().getSimpleName());
        }
    }

    private void genParameterStores() {
        List<ast.Declaration> params = function.gatherParams();

        //Store the first 8 args in the virt reg slots
        for (int i = 0; i < params.size() && i < 8; i++)
            storeFrame("x" + i, frameLayout.stackOffset("%" + params.get(i).naming()));


        //Unsupported for now: parameters after the first 8 arrive from the caller stack
        if (params.size() > 8)
            writer.println("\t//TODO: load parameters beyond x7 from the caller stack area");
    }

    private void genBinary(BinaryInstruction binary) {
        //Let's use x9 and x10 for left and right
        loadOperand(binary.left, "x9");
        loadOperand(binary.right, "x10");

        if (binary.op.isComp()) {
            writer.println("\tcmp x9, x10");
            writer.println("\tcset x9, " + condition(binary.op));
        }
        else {
            //Arithmetic/boolean integer operations map directly to ARM ops
            switch (binary.op) {
                case ADD -> writer.println("\tadd x9, x9, x10");
                case SUB -> writer.println("\tsub x9, x9, x10");
                case MUL -> writer.println("\tmul x9, x9, x10");
                case SDIV -> writer.println("\tsdiv x9, x9, x10");
                case AND -> writer.println("\tand x9, x9, x10");
                case OR -> writer.println("\torr x9, x9, x10");
                case XOR -> writer.println("\teor x9, x9, x10");
                default -> throw new IllegalStateException("unexpected comparison op");
            }
        }

        storeRegister("x9", binary.res);
    }

    private void genLoad(loadInstruction load) {
        loadAddress(load.op, "x9");
        writer.println("\tldr x10, [x9]");
        storeRegister("x10", load.res);
    }

    private void genStore(storeInstruction store) {
        loadOperand(store.left, "x10");
        loadAddress(store.right, "x9");
        writer.println("\tstr x10, [x9]");
    }

    private void genGep(gepInstruction gep) {
        loadOperand(gep.value, "x9");

        int offset = typeLayout.fieldOffset(gep.st, gep.index);
        if (offset != 0) {
            writer.println("\tadd x9, x9, #" + offset);
        }

        storeRegister("x9", gep.res);
    }

    private void genTernary(TernaryInstruction ternary) {
        loadOperand(ternary.val, "x9");
        storeRegister("x9", ternary.res);
    }

    private void genCopy(ArmCopyInstr copy) {
        //Copies become a load into x9 and a spill to the target
        loadOperand(copy.value, "x9");
        storeRegister("x9", copy.res);
    }

    private void genCall(callInstruction call) {
        for (int i = 0; i < call.args.size() && i < 8; i++)
            loadOperand(call.args.get(i), "x" + i);

        //Unsupported for now: arguments after the first 8 must be passed on the caller stack
        if (call.args.size() > 8)
            writer.println("\t//TODO: pass arguments beyond x7 on the caller stack");

        //Branch-with-link calls the function and saves the return address in x30
        writer.println("\tbl " + call.functionName);

        //Non-void calls
        if (call.res != null)
            storeRegister("x0", call.res);
    }

    private void genEpilogue() {
        //Undo the frame alloc, then restore the call frame + ret, then return
        if (frameLayout.frameSize() > 0)
            writer.println("\tadd sp, sp, #" + frameLayout.frameSize());

        writer.println("\tldp x29, x30, [sp], #16");
        writer.println("\tret");
    }

    //Need to get a flat list of the instr for a func for scanning
    private List<Instruction> allInstructions(List<BBlock> blocks) {
        List<Instruction> instructions = new ArrayList<>();

        for (BBlock block : blocks)
            instructions.addAll(block.getBody());

        return instructions;
    }

    private void loadOperand(Operand op, String target) {
        if (op instanceof RegisterOperand register) {
            loadRegister(register, target);
        }
        else if (op instanceof LiteralOperand literal) {
            writer.println("\tmov " + target + ", #" + literal.value);
        }
        else if (op instanceof NullOperand) {
            writer.println("\tmov " + target + ", #0");
        }
        else {
            throw new IllegalStateException("unsupported operand " + op.getClass().getSimpleName());
        }
    }

    private void loadRegister(RegisterOperand register, String target) {
        //Is the target global?
        if (register.name.startsWith("@")) {
            loadGlobalAddress(register.name, target);
            writer.println("\tldr " + target + ", [" + target + "]");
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
        if (register.name.startsWith("@")) {
            loadGlobalAddress(register.name, target);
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
        if (!frameLayout.hasStackSlot(target))
            throw new IllegalStateException("missing stack slot for " + target.name);

        storeFrame(source, frameLayout.stackOffset(target));
    }

    //ARM64 needs to materialize the address first through adrp for globals
    private void loadGlobalAddress(String name, String target) {
        String symbol = name.substring(1);
        writer.println("\tadrp " + target + ", " + symbol);
        writer.println("\tadd " + target + ", " + target + ", :lo12:" + symbol);
    }

    private void loadFrame(String target, int offset) {
        writer.println("\tldur " + target + ", [x29, #" + offset + "]");
    }

    //STUR is the signed-offset store counterpart to LDUR
    private void storeFrame(String source, int offset) {
        writer.println("\tstur " + source + ", [x29, #" + offset + "]");
    }

    private void loadFrameAddress(String target, int offset) {
        if (offset < 0)
            writer.println("\tsub " + target + ", x29, #" + (-offset));
        else
            writer.println("\tadd " + target + ", x29, #" + offset);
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

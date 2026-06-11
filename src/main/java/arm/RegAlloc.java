package arm;

import ast.Declaration;
import llvm.BBlock;
import llvm.instruction.AllocaInstruction;
import llvm.instruction.Instruction;
import llvm.instruction.callInstruction;
import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.optimization.InstUtil;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RegAlloc {
    //Use caller-saved registers for short-lived values
    private static final List<String> CallerRegs = List.of("x9", "x10", "x11", "x12", "x13", "x14", "x15");
    //Use callee-saved registers for values that survive calls
    private static final List<String> CalleeRegs = List.of("x19", "x20", "x21", "x22", "x23", "x24", "x25", "x26", "x27", "x28");
    private static final List<String> PhysRegs = allRegs();

    private final InstUtil instUtil = new InstUtil();

    //Run liveness, interference building, and coloring for one function
    public RegMap allocate(List<BBlock> blocks, List<Declaration> params) {
        Set<String> candidates = collectCandidates(blocks, params);
        Set<String> callLive = collectCallLive(blocks);
        callLive.retainAll(candidates);

        Map<String, Set<String>> graph = buildInterference(blocks, candidates);
        Map<String, String> colors = color(graph, callLive);

        RegMap allocation = new RegMap();

        for (String candidate : candidates) {
            String color = colors.get(candidate);

            if (color == null)
                allocation.spill(candidate);
            else
                allocation.assign(candidate, color);
        }

        return allocation;
    }

    //Collect virtual registers that are safe to color
    private Set<String> collectCandidates(List<BBlock> blocks, List<Declaration> params) {
        Set<String> candidates = new HashSet<>();
        Set<String> nonAllocatable = new HashSet<>();

        //Parameters start in ABI registers but still need allocator homes
        for (Declaration param : params)
            candidates.add("%" + param.naming());

        for (BBlock block : blocks) {
            for (Instruction instruction : block.getBody()) {
                if (instruction instanceof AllocaInstruction alloca)
                    nonAllocatable.add(alloca.res.name);

                RegisterOperand def = def(instruction);
                if (def != null)
                    addCandidate(candidates, def);

                for (RegisterOperand use : uses(instruction))
                    addCandidate(candidates, use);
            }
        }

        candidates.removeAll(nonAllocatable);
        return candidates;
    }

    //Find values that remain live over a call instruction
    private Set<String> collectCallLive(List<BBlock> blocks) {
        Map<BBlock, Set<String>> liveOut = liveOut(blocks);
        Set<String> callLive = new HashSet<>();

        //Values live across calls need callee-saved registers
        for (BBlock block : blocks) {
            Set<String> live = new HashSet<>(liveOut.get(block));
            List<Instruction> body = block.getBody();

            for (int i = body.size() - 1; i >= 0; i--) {
                Instruction instruction = body.get(i);

                RegisterOperand def = def(instruction);

                if (instruction instanceof callInstruction) {
                    Set<String> across = new HashSet<>(live);

                    if (def != null)
                        across.remove(def.name);

                    callLive.addAll(across);
                }

                if (def != null)
                    live.remove(def.name);

                for (RegisterOperand use : uses(instruction))
                    live.add(use.name);
            }
        }

        callLive.removeIf(RegAlloc::isGlobal);
        return callLive;
    }

    //Build an undirected graph where edges mean values cannot share a register
    private Map<String, Set<String>> buildInterference(List<BBlock> blocks, Set<String> candidates) {
        Map<BBlock, Set<String>> liveOut = liveOut(blocks);
        Map<String, Set<String>> graph = new HashMap<>();

        //Each definition interferes with values live after that definition
        for (String candidate : candidates)
            graph.put(candidate, new HashSet<>());

        for (BBlock block : blocks) {
            Set<String> live = new HashSet<>(liveOut.get(block));
            List<Instruction> body = block.getBody();

            for (int i = body.size() - 1; i >= 0; i--) {
                Instruction instruction = body.get(i);
                RegisterOperand def = def(instruction);

                if (def != null && candidates.contains(def.name)) {
                    graph.putIfAbsent(def.name, new HashSet<>());
                    for (String liveName : live) {
                        if (candidates.contains(liveName))
                            addEdge(graph, def.name, liveName);
                    }
                }

                if (def != null)
                    live.remove(def.name);

                for (RegisterOperand use : uses(instruction))
                    live.add(use.name);

                addLiveClique(graph, live, candidates);
            }
        }

        return graph;
    }

    //Compute live-out sets for every block using standard dataflow equations
    private Map<BBlock, Set<String>> liveOut(List<BBlock> blocks) {
        Map<BBlock, Set<String>> use = new HashMap<>();
        Map<BBlock, Set<String>> def = new HashMap<>();
        Map<BBlock, Set<String>> liveIn = new HashMap<>();
        Map<BBlock, Set<String>> liveOut = new HashMap<>();

        //Build local use and def sets before the fixed-point pass
        for (BBlock block : blocks) {
            Set<String> blockUse = new HashSet<>();
            Set<String> blockDef = new HashSet<>();

            for (Instruction instruction : block.getBody()) {
                for (RegisterOperand used : uses(instruction)) {
                    if (!blockDef.contains(used.name))
                        blockUse.add(used.name);
                }

                RegisterOperand defined = def(instruction);
                if (defined != null)
                    blockDef.add(defined.name);
            }

            blockUse.removeIf(RegAlloc::isGlobal);
            blockDef.removeIf(RegAlloc::isGlobal);
            use.put(block, blockUse);
            def.put(block, blockDef);
            liveIn.put(block, new HashSet<>());
            liveOut.put(block, new HashSet<>());
        }

        boolean changed;
        do {
            changed = false;

            //Walk backward until the block live sets stop changing
            for (int i = blocks.size() - 1; i >= 0; i--) {
                BBlock block = blocks.get(i);
                Set<String> newOut = new HashSet<>();

                for (BBlock succ : block.GetSucc())
                    newOut.addAll(liveIn.getOrDefault(succ, Set.of()));

                Set<String> newIn = new HashSet<>(use.get(block));
                Set<String> outMinusDef = new HashSet<>(newOut);
                outMinusDef.removeAll(def.get(block));
                newIn.addAll(outMinusDef);

                if (!newOut.equals(liveOut.get(block))) {
                    liveOut.put(block, newOut);
                    changed = true;
                }

                if (!newIn.equals(liveIn.get(block))) {
                    liveIn.put(block, newIn);
                    changed = true;
                }
            }
        } while (changed);

        return liveOut;
    }

    //Color the interference graph with caller and callee-saved register choices
    private Map<String, String> color(Map<String, Set<String>> graph, Set<String> callLive) {
        Map<String, Set<String>> work = copyGraph(graph);
        ArrayDeque<String> stack = new ArrayDeque<>();
        Set<String> possibleSpills = new HashSet<>();

        //Simplify the graph using the standard coloring stack
        while (!work.isEmpty()) {
            String node = lowDegreeNode(work);

            if (node == null) {
                node = highestDegreeNode(work);
                possibleSpills.add(node);
            }

            stack.push(node);
            removeNode(work, node);
        }

        Map<String, String> colors = new HashMap<>();
        while (!stack.isEmpty()) {
            String node = stack.pop();
            Set<String> unavailable = new HashSet<>();

            //Pick the first register not used by an already-colored neighbor
            for (String neighbor : graph.getOrDefault(node, Set.of())) {
                String color = colors.get(neighbor);
                if (color != null)
                    unavailable.add(color);
            }

            String selected = null;
            for (String reg : choices(node, callLive)) {
                if (!unavailable.contains(reg)) {
                    selected = reg;
                    break;
                }
            }

            if (selected != null)
                colors.put(node, selected);
            else if (!possibleSpills.contains(node))
                colors.remove(node);
        }

        return colors;
    }

    //Restrict call-live values to callee-saved registers
    private List<String> choices(String node, Set<String> callLive) {
        if (callLive.contains(node))
            return CalleeRegs;

        return PhysRegs;
    }

    //Find a graph node that can definitely be colored later
    private String lowDegreeNode(Map<String, Set<String>> graph) {
        for (Map.Entry<String, Set<String>> entry : graph.entrySet()) {
            if (entry.getValue().size() < PhysRegs.size())
                return entry.getKey();
        }

        return null;
    }

    //Pick a spill candidate when no low-degree node exists
    private String highestDegreeNode(Map<String, Set<String>> graph) {
        String best = null;
        int bestDegree = -1;

        for (Map.Entry<String, Set<String>> entry : graph.entrySet()) {
            if (entry.getValue().size() > bestDegree) {
                best = entry.getKey();
                bestDegree = entry.getValue().size();
            }
        }

        return best;
    }

    //Make a mutable copy for graph simplification
    private Map<String, Set<String>> copyGraph(Map<String, Set<String>> graph) {
        Map<String, Set<String>> copy = new HashMap<>();

        for (Map.Entry<String, Set<String>> entry : graph.entrySet())
            copy.put(entry.getKey(), new HashSet<>(entry.getValue()));

        return copy;
    }

    //Remove a node and all reverse edges from the work graph
    private void removeNode(Map<String, Set<String>> graph, String node) {
        Set<String> neighbors = graph.remove(node);

        if (neighbors == null)
            return;

        for (String neighbor : neighbors) {
            Set<String> neighborSet = graph.get(neighbor);
            if (neighborSet != null)
                neighborSet.remove(node);
        }
    }

    //Add a symmetric interference edge
    private void addEdge(Map<String, Set<String>> graph, String left, String right) {
        if (left.equals(right))
            return;

        graph.computeIfAbsent(left, ignored -> new HashSet<>()).add(right);
        graph.computeIfAbsent(right, ignored -> new HashSet<>()).add(left);
    }

    //Conservatively connect every simultaneously live value
    private void addLiveClique(Map<String, Set<String>> graph, Set<String> live, Set<String> candidates) {
        List<String> liveCandidates = new ArrayList<>();

        for (String name : live) {
            if (candidates.contains(name))
                liveCandidates.add(name);
        }

        for (int i = 0; i < liveCandidates.size(); i++) {
            for (int j = i + 1; j < liveCandidates.size(); j++)
                addEdge(graph, liveCandidates.get(i), liveCandidates.get(j));
        }
    }

    //Get the defined register for both LLVM and ARM-copy instructions
    private RegisterOperand def(Instruction instruction) {
        if (instruction instanceof ArmCopyInstr copy)
            return copy.res;

        return instUtil.defReg(instruction);
    }

    //Get register uses for both LLVM and ARM-copy instructions
    private List<RegisterOperand> uses(Instruction instruction) {
        List<RegisterOperand> result = new ArrayList<>();

        if (instruction instanceof ArmCopyInstr copy) {
            addUse(result, copy.value);
            return result;
        }

        for (Operand operand : instUtil.usedOps(instruction))
            addUse(result, operand);

        return result;
    }

    //Resolve replacement chains before recording a use
    private void addUse(List<RegisterOperand> result, Operand operand) {
        if (operand instanceof RegisterOperand register) {
            RegisterOperand resolved = register.resolveRegister();
            if (resolved != null && !isGlobal(resolved.name))
                result.add(resolved);
        }
    }

    //Resolve replacement chains before adding a candidate
    private void addCandidate(Set<String> candidates, RegisterOperand register) {
        RegisterOperand resolved = register.resolveRegister();
        if (resolved != null && !isGlobal(resolved.name))
            candidates.add(resolved.name);
    }

    //Globals are addressed by symbols, not allocated into local registers
    private static boolean isGlobal(String name) {
        return name.startsWith("@");
    }

    //Build the full physical register pool in priority order
    private static List<String> allRegs() {
        List<String> regs = new ArrayList<>(CallerRegs);
        regs.addAll(CalleeRegs);
        return regs;
    }
}

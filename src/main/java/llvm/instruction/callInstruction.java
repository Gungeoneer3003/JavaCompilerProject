package llvm.instruction;

import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.Type;

import java.util.ArrayList;
import java.util.List;

public class callInstruction
extends AbstractInstruction {
    public RegisterOperand res;
    public Type t;
    public String functionName;
    public ArrayList<Operand> args = new ArrayList<>();
    public boolean returnsVoid;

    //Note: isPure not put here because it could have side effects

    public static callInstruction voidCall(String functionName, Operand... args) {
        //Set up a call that has no result register
        callInstruction call = new callInstruction();
        call.functionName = functionName;
        call.returnsVoid = true;
        call.args.addAll(List.of(args));

        return call;
    }

    //Set up a different constructor for if it's a value that's needed
    public static callInstruction valueCall(RegisterOperand res, Type t, String functionName, Operand... args) {
        //Set up a call that stores its result
        callInstruction call = new callInstruction();
        call.res = res;
        call.t = t;
        call.functionName = functionName;
        call.args.addAll(List.of(args));

        return call;
    }

    //One more constructor for ordinary cases (like it's an operand)
    public static callInstruction plainCall(Type t, String functionName, Operand... args) {
        //Set up a non-void call where the result is ignored
        callInstruction call = new callInstruction();
        call.t = t;
        call.functionName = functionName;
        call.args.addAll(List.of(args));

        return call;
    }

    @Override
    public String toString() {
        //Print optional assignment, return type, name, and typed args
        StringBuilder sb = new StringBuilder();

        if (!returnsVoid && res != null) {
            sb.append(res).append(" = ");
        }

        sb.append("call ");
        sb.append(returnsVoid ? "void" : t.toString());
        sb.append(" @").append(functionName).append("(");

        for (int i = 0; i < args.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }

            Operand arg = args.get(i);
            sb.append(arg.getType()).append(" ").append(arg);
        }

        sb.append(")");
        return sb.toString();
    }
}

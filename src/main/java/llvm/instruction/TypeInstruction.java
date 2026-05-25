package llvm.instruction;

import llvm.type.Type;

import java.util.ArrayList;
import java.util.List;

public class TypeInstruction
extends AbstractInstruction {
    public String name;
    public List<Type> members = new ArrayList<>();

    @Override
    public String toString() {
        //Struct type declarations list each field type in order
        StringBuilder sb = new StringBuilder();
        sb.append(name).append(" = type {");

        for (int i = 0; i < members.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }

            sb.append(members.get(i));
        }

        sb.append("}");
        return sb.toString();
    }
}

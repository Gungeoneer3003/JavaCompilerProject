package arm;

import llvm.type.IntType;
import llvm.type.PtrType;
import llvm.type.StructType;
import llvm.type.Type;

//ARM64 needs more info on the types than in LLVM, so let's lay that out here
public class TypeLayout {
    public int sizeOf(Type type) {
        return switch (type) {
            case IntType t -> 8;
            case PtrType t -> 8;
            case StructType structType -> {
                int size = 0;

                for (Type member : structType.members)
                    size += sizeOf(member);

                yield size;
            }

            default -> 8;
        };
    }

    //This is for gep, since it needs the byte offset for index N
    public int fieldOffset(StructType type, int index) {
        int offset = 0;

        for (int i = 0; i < index && i < type.members.size(); i++) {
            offset += sizeOf(type.members.get(i));
        }

        return offset;
    }
}

package ast;

import java.util.HashMap;

public interface Type
{
    public default void check(HashMap<String, HashMap<String, Type>> st) {
        if(this instanceof StructType structVar) {
            if(!(st.containsKey(structVar.naming()))) {
                System.out.println("There's no struct of name " + structVar.naming());
                System.exit(1);
            }
        }
    }

    public llvm.type.Type translate();
}

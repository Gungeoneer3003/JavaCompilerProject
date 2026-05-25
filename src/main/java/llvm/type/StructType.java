package llvm.type;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StructType
extends AbstractType {
    String name;
    public int count = 0;
    public List<Type> members = new ArrayList<>();
    public Map<String, Integer> fieldIndex = new HashMap<>(); //For finding the data member name

    public StructType(String n) {
        this.name = n;
    }

    public String naming() {
        //Return the LLVM struct name
        return this.name;
    }

    @Override
    public String toString() {
        return this.name;
    }
}

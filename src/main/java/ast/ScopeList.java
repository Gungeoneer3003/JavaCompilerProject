package ast;

import java.util.ArrayList;
import java.util.HashMap;

//Note: this is one of my own classes
//It should help with having multiple scopes

public class ScopeList {
    private ArrayList<HashMap<String, Type>> data = new ArrayList<>();
    private Integer count = -1;


    public void addScope(HashMap<String, Type> newData) {
        this.data.add(newData);
        this.count += 1;
    }

    public void pop() {
        if(count >= 0) {
            this.data.removeLast();
            count--;
        }
    }

    public Type search(String str) {
        for(int i = count; i >= 0; i--) {
            if(data.get(i).containsKey(str))
                return data.get(i).get(str);
        }

        System.out.println("The variable " + str + " was not found");
        System.exit(1);
        return new NullType();
    }

    public boolean present(String str) {
        for(int i = count; i >= 0; i--) {
            if(data.get(i).containsKey(str))
                return true;
        }

        return false;
    }

}

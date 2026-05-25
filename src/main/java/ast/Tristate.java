package ast;

import java.util.HashMap;
import java.util.List;

public record Tristate(ScopeList s,
                       HashMap<String, HashMap<String, Type>> st,
                       HashMap<String, List<Type>> fs) {}

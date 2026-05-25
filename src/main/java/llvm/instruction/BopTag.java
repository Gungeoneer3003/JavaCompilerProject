package llvm.instruction;



public enum BopTag {
    ADD("add", false),
    MUL("mul", false),
    SDIV("sdiv", false),
    SUB("sub", false),
    AND("and", false),
    OR("or", false),
    XOR("xor", false),

    EQ("eq", true),
    NE("ne", true),
    SGT("sgt", true),
    SGE("sge", true),
    SLE("sle", true),
    SLT("slt", true);

    private String bop;
    private boolean comp;

    BopTag(String bop, boolean comp) {
        this.bop = bop;
        this.comp = comp;
    }

    public boolean isComp() {
        return comp;
    }

    public String tag() {
        return bop;
    }
}

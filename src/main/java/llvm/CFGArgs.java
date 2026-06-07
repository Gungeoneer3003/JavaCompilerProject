package llvm;

public class CFGArgs {
    public boolean useRegs;
    public boolean sscp;
    public boolean uce;
    public boolean llvm; //Don't lower to llvm if true

    public CFGArgs() {
        this(false, false, false, false);
    }

    //uh maybe I should make a list or vector and pass that instead
    public CFGArgs(boolean llvm, boolean useRegs, boolean sscp, boolean uce) {
        this.llvm = llvm;
        this.useRegs = useRegs;
        this.sscp = sscp;
        this.uce = uce;
    }
}

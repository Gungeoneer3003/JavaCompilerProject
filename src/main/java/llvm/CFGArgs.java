package llvm;

public class CFGArgs {
    public boolean useRegs;
    public boolean sscp;
    public boolean uce;

    public CFGArgs() {
        this(false, false, false);
    }

    public CFGArgs(boolean useRegs, boolean sscp, boolean uce) {
        this.useRegs = useRegs;
        this.sscp = sscp;
        this.uce = uce;
    }
}

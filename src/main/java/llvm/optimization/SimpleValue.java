package llvm.optimization;

public class SimpleValue {
    public enum Type {
        TOP,
        CONST,
        BOT
    }

    public final Type t;
    public final int value;

    private SimpleValue(Type t, int value) {
        this.t = t;
        this.value = value;
    }

    public static SimpleValue bot() {
        return new SimpleValue(Type.BOT, 0);
    }

    public static SimpleValue top() {
        return new SimpleValue(Type.TOP, 0);
    }

    public static SimpleValue constant(int value) {
        return new SimpleValue(Type.CONST, value);
    }

    public boolean isConst() {
        return this.t == Type.CONST;
    }

    public SimpleValue join(SimpleValue other) {
        //Handle the Bot cases
        if (this.t == Type.BOT)
            return other;

        if (other.t == Type.BOT)
            return this;

        //Handle the top cases
        if (this.t == Type.TOP ||  other.t == Type.TOP)
            return top();

        //Both are const and both match in value?
        if (this.value == other.value)
            return this;

        //Only remaining case is they don't match
        return top();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof SimpleValue other)) {
            return false;
        }

        return this.t == other.t && this.value == other.value;
    }
}

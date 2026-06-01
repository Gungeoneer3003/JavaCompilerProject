package llvm.instruction;

import llvm.operand.Operand;
import llvm.operand.RegisterOperand;
import llvm.type.Type;

/*
This should work for only the following cases
add, mul, sdiv, sub
and, or, xor

 */


public class BinaryInstruction
extends AbstractInstruction {
    public RegisterOperand res;
    public BopTag op;
    public Type t;
    public Operand left;
    public Operand right;

    @Override
    public String toString() {
        //Comparisons use icmp, while arithmetic and boolean ops use the op directly
        if (op.isComp()) {
            return res + " = icmp " + op.tag() + " " + t + " " + left + ", " + right;
        }

        return res + " = " + op.tag() + " " + t + " " + left + ", " + right;
    }

    @Override
    public boolean isPure() {
        return true;
    }}

package ast;

import llvm.BBlock;

import java.util.HashMap;
import java.util.concurrent.locks.Condition;

public interface Statement
{
    void check(Tristate ts, Ret r);
    BBlock translate(BBlock bb);
}

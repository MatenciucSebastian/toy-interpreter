package interpreter.model.stmt;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import java.util.Optional;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.BoolValue;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;

public record IfStmt(IExp cond, IStmt thenS, IStmt elseS) implements IStmt {
    @Override public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue val = cond.eval(state.getSymTable(), state.getHeap());
        if (!(val instanceof BoolValue(boolean b)))
            throw new StatementException("Condition is not a boolean");

        state.getExeStack().push(b ? thenS : elseS);
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!cond.typecheck(typeEnv).equals(new BoolType()))
            throw new TypeCheckException("the condition of " + this + " is not a boolean");
        thenS.typecheck(typeEnv.copy());            // copies: a declaration in a branch stays in the branch
        elseS.typecheck(typeEnv.copy());
        return typeEnv;
    }

    @Override public String toString() { return "(if " + cond + " then " + thenS + " else " + elseS + ")"; }
}
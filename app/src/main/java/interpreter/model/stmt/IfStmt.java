package interpreter.model.stmt;
import interpreter.model.PrgState;
import java.util.Optional;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.BoolValue;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;

public record IfStmt(IExp cond, IStmt thenS, IStmt elseS) implements IStmt {
    @Override public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue val = cond.eval(state.getSymTable(), state.getHeap());
        if (!(val instanceof BoolValue(boolean b)))
            throw new StatementException("Condition is not a boolean");

        state.getExeStack().push(b ? thenS : elseS);
        return Optional.empty();
    }
    @Override public String toString() { return "(if " + cond + " then " + thenS + " else " + elseS + ")"; }
}
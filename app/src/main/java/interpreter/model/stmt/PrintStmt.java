package interpreter.model.stmt;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;
import java.util.Optional;
import interpreter.model.exp.IExp;
import interpreter.exceptions.MyException;

public record PrintStmt(IExp exp) implements IStmt {
    @Override public Optional<PrgState> execute(PrgState state) throws MyException {
        state.getOut().add(exp.eval(state.getSymTable(), state.getHeap()));
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        exp.typecheck(typeEnv);                     // any type can be printed, but it must have one
        return typeEnv;
    }

    @Override public String toString() { return "print(" + exp + ")"; }
}
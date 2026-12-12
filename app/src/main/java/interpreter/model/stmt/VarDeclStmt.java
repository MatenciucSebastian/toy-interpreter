package interpreter.model.stmt;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import java.util.Optional;
import interpreter.model.type.IType;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;

public record VarDeclStmt(String name, IType type) implements IStmt {
    @Override public Optional<PrgState> execute(PrgState state) throws MyException {
        if (state.getSymTable().isDefined(name))
            throw new StatementException("Variable " + name + " already declared");
        state.getSymTable().put(name, type.defaultValue());
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (typeEnv.isDefined(name))
            throw new TypeCheckException("variable " + name + " is already declared");
        typeEnv.put(name, type);                    // the only statement that changes the environment
        return typeEnv;
    }

    @Override public String toString() { return type + " " + name; }
}
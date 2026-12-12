package interpreter.model.stmt;
import interpreter.model.PrgState;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;
import java.util.Optional;

public interface IStmt {
    Optional<PrgState> execute(PrgState state) throws MyException;

    // the type environment after the statement
    IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException;
}
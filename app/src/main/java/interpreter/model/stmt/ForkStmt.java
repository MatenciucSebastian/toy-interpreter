package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyStack;
import java.util.Optional;

public record ForkStmt(IStmt stmt) implements IStmt {      // S14
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        // the child has its own stack and a copy of the SymTable; Heap, FileTable and Out are shared
        PrgState child = new PrgState(new MyStack<>(), state.getSymTable().copy(), state.getOut(),
                state.getFileTable(), state.getHeap(), stmt);
        return Optional.of(child);
    }

    @Override public String toString() { return "fork(" + stmt + ")"; }
}

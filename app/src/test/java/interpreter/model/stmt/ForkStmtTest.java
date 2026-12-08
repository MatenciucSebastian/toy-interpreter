package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {
    private PrgState parent;

    @BeforeEach
    void setUp() throws MyException {
        parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
    }

    @Test
    void forkCreatesAChildWithANewIdAndTheStatementOnItsStack() throws MyException {
        IStmt body = new NopStmt();
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertEquals(body, child.getExeStack().pop());
        assertTrue(child.getExeStack().isEmpty());
    }

    @Test
    void theChildSharesHeapFileTableAndOutButCopiesTheSymTable() throws MyException {
        PrgState child = new ForkStmt(new NopStmt()).execute(parent).orElseThrow();

        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertSame(parent.getOut(), child.getOut());
        assertNotSame(parent.getSymTable(), child.getSymTable());
        assertEquals(parent.getSymTable().toMap(), child.getSymTable().toMap());
    }

    @Test
    void aChangeOfAVariableInTheChildIsNotSeenByTheParent() throws MyException {
        PrgState child = new ForkStmt(new AssignStmt("v", new ValueExp(new IntValue(32)))).execute(parent).orElseThrow();
        child.oneStep();

        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }
}

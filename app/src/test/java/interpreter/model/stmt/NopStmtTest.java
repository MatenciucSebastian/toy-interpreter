package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.adt.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class NopStmtTest {
    private PrgState state;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
    }

    @Test
    void executeLeavesStateUnchanged() throws MyException {
        IStmt nop = new NopStmt();
        var result = nop.execute(state);

        assertTrue(result.isEmpty());
    }

    @Test
    void typecheckLeavesTheEnvironmentUnchanged() throws MyException {
        IDictionary<String, IType> typeEnv = new MyDictionary<>();
        typeEnv.put("v", new IntType());
        assertEquals(Map.of("v", new IntType()), new NopStmt().typecheck(typeEnv).toMap());
    }
}
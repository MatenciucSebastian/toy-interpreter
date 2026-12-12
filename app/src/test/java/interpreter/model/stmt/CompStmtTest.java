package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.adt.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class CompStmtTest {
    private PrgState state;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
    }

    @Test
    void executePushesStatementsInReverseOrder() throws MyException {
        IStmt s1 = new NopStmt();
        IStmt s2 = new NopStmt();
        IStmt comp = new CompStmt(s1, s2);

        comp.execute(state);

        assertEquals(s1, state.getExeStack().pop());
        assertEquals(s2, state.getExeStack().pop());
    }

    @Test
    void typecheckUsesTheEnvironmentOfTheFirstStatementForTheSecond() throws MyException {
        IStmt declareAndPrint = new CompStmt(new VarDeclStmt("v", new IntType()), new PrintStmt(new VarExp("v")));
        assertEquals(Map.of("v", new IntType()), declareAndPrint.typecheck(new MyDictionary<>()).toMap());

        IStmt printAndDeclare = new CompStmt(new PrintStmt(new VarExp("v")), new VarDeclStmt("v", new IntType()));
        assertThrows(TypeCheckException.class, () -> printAndDeclare.typecheck(new MyDictionary<>()));
    }
}
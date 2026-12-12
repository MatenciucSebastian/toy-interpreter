package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.adt.*;
import interpreter.model.exp.ValueExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IfStmtTest {
    private PrgState state;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
    }

    @Test
    void trueConditionPushesThenStatement() throws MyException {
        IStmt thenS = new NopStmt();
        IStmt elseS = new NopStmt();
        IStmt stmt = new IfStmt(new ValueExp(new BoolValue(true)), thenS, elseS);

        stmt.execute(state);
        assertEquals(thenS, state.getExeStack().pop());
    }

    @Test
    void falseConditionPushesElseStatement() throws MyException {
        IStmt thenS = new NopStmt();
        IStmt elseS = new PrintStmt(new ValueExp(new IntValue(0)));
        IStmt stmt = new IfStmt(new ValueExp(new BoolValue(false)), thenS, elseS);

        stmt.execute(state);

        assertEquals(elseS, state.getExeStack().pop());
    }

    @Test
    void nonBooleanConditionThrows() {
        IStmt stmt = new IfStmt(new ValueExp(new IntValue(1)), new NopStmt(), new NopStmt());
        var ex = assertThrows(StatementException.class, () -> stmt.execute(state));
        assertTrue(ex.getMessage().contains("not a boolean"));
    }

    private static final IExp TRUE = new ValueExp(new BoolValue(true));

    @Test
    void aVariableDeclaredInABranchIsUnknownAfterTheIf() throws MyException {
        // both branches declare x: each one is checked in its own copy
        IStmt stmt = new IfStmt(TRUE, new VarDeclStmt("x", new IntType()), new VarDeclStmt("x", new IntType()));
        assertTrue(stmt.typecheck(new MyDictionary<>()).toMap().isEmpty());

        IStmt program = new CompStmt(stmt, new PrintStmt(new VarExp("x")));
        var ex = assertThrows(TypeCheckException.class, () -> program.typecheck(new MyDictionary<>()));
        assertEquals("variable x is not declared", ex.getMessage());
    }

    @Test
    void typecheckRejectsANonBooleanCondition() {
        IStmt stmt = new IfStmt(new ValueExp(new IntValue(1)), new NopStmt(), new NopStmt());
        var ex = assertThrows(TypeCheckException.class, () -> stmt.typecheck(new MyDictionary<>()));
        assertEquals("the condition of (if 1 then nop else nop) is not a boolean", ex.getMessage());
    }

    @Test
    void typecheckFindsAnErrorInEitherBranch() {
        IStmt bad = new PrintStmt(new VarExp("x"));
        assertThrows(TypeCheckException.class,
                () -> new IfStmt(TRUE, bad, new NopStmt()).typecheck(new MyDictionary<>()));
        assertThrows(TypeCheckException.class,
                () -> new IfStmt(TRUE, new NopStmt(), bad).typecheck(new MyDictionary<>()));
    }
}
package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.type.IType;
import interpreter.model.adt.*;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class AssignStmtTest {
    private PrgState state;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
    }

    @Test
    void validAssignmentUpdatesSymTable() throws MyException {
        state.getSymTable().put("v", new IntValue(0));
        IStmt stmt = new AssignStmt("v", new ValueExp(new IntValue(5)));
        stmt.execute(state);
        assertEquals(new IntValue(5), state.getSymTable().lookup("v"));
    }

    @Test
    void undeclaredVariableThrows() {
        IStmt stmt = new AssignStmt("missing", new ValueExp(new IntValue(5)));
        var ex = assertThrows(StatementException.class, () -> stmt.execute(state));
        assertTrue(ex.getMessage().contains("not declared"));
    }

    @Test
    void typeMismatchThrows() throws MyException {
        state.getSymTable().put("v", new IntValue(0));
        IStmt stmt = new AssignStmt("v", new ValueExp(new BoolValue(true)));
        var ex = assertThrows(StatementException.class, () -> stmt.execute(state));
        assertTrue(ex.getMessage().contains("do not match"));
    }

    @Test
    void typecheckAcceptsAnExpressionOfTheDeclaredType() throws MyException {
        IDictionary<String, IType> typeEnv = new MyDictionary<>();
        typeEnv.put("v", new IntType());
        IStmt stmt = new AssignStmt("v", new ValueExp(new IntValue(5)));
        assertEquals(Map.of("v", new IntType()), stmt.typecheck(typeEnv).toMap());
    }

    @Test
    void typecheckRejectsAnUndeclaredVariable() {
        IStmt stmt = new AssignStmt("missing", new ValueExp(new IntValue(5)));
        var ex = assertThrows(TypeCheckException.class, () -> stmt.typecheck(new MyDictionary<>()));
        assertEquals("variable missing is not declared", ex.getMessage());
    }

    @Test
    void typecheckRejectsAnExpressionOfAnotherType() {
        // int v; v = true
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", new ValueExp(new BoolValue(true))));
        var ex = assertThrows(TypeCheckException.class, () -> program.typecheck(new MyDictionary<>()));
        assertEquals("assignment v=true: the variable has type int, the expression has type bool", ex.getMessage());
    }
}
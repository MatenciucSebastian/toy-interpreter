package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.adt.*;
import interpreter.model.exp.ValueExp;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class PrintStmtTest {
    private PrgState state;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
    }

    @Test
    void executeEvaluatesExpressionAndAddsToOut() throws MyException {
        IStmt print = new PrintStmt(new ValueExp(new IntValue(10)));
        print.execute(state);

        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(10), state.getOut().get(0));
    }

    @Test
    void typecheckAcceptsAnExpressionOfAnyType() throws MyException {
        IDictionary<String, IType> typeEnv = new MyDictionary<>();
        typeEnv.put("a", new RefType(new IntType()));
        for (IExp exp : List.of(new ValueExp(new IntValue(1)), new ValueExp(new BoolValue(true)), new VarExp("a")))
            assertEquals(Map.of("a", new RefType(new IntType())), new PrintStmt(exp).typecheck(typeEnv).toMap());
    }

    @Test
    void typecheckRejectsAnExpressionWithoutAType() {
        IStmt print = new PrintStmt(new VarExp("x"));
        var ex = assertThrows(TypeCheckException.class, () -> print.typecheck(new MyDictionary<>()));
        assertEquals("variable x is not declared", ex.getMessage());
    }
}
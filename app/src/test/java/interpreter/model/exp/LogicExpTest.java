package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.BoolType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LogicExpTest {
    private IDictionary<String, IValue> symTable;
    private final IHeap heap = new MyHeap();

    private static IExp boolExp(boolean b) { return new ValueExp(new BoolValue(b)); }

    @BeforeEach
    void setUp() {
        symTable = new MyDictionary<>();
    }

    @Test
    void logicalAndOrWorkCorrectly() throws MyException {
        IExp andExp = new LogicExp(LogicOp.AND, boolExp(true), boolExp(false));
        assertEquals(new BoolValue(false), andExp.eval(symTable, heap));

        IExp orExp = new LogicExp(LogicOp.OR, boolExp(true), boolExp(false));
        assertEquals(new BoolValue(true), orExp.eval(symTable, heap));
    }

    @Test
    void nonBooleanOperandThrows() {
        IExp e = new LogicExp(LogicOp.AND, boolExp(true), new ValueExp(new IntValue(1)));
        var ex = assertThrows(ExpressionException.class, () -> e.eval(symTable, heap));
        assertTrue(ex.getMessage().contains("Second operand not a boolean"));
    }

    @Test
    void everyOperatorHasTypeBool() throws MyException {
        for (LogicOp op : LogicOp.values())
            assertEquals(new BoolType(),
                    new LogicExp(op, boolExp(true), boolExp(false)).typecheck(new MyDictionary<>()));
    }

    @Test
    void theTypeCheckerRejectsAnOperandThatIsNotABoolean() {
        IExp one = new ValueExp(new IntValue(1));
        var first = assertThrows(TypeCheckException.class,
                () -> new LogicExp(LogicOp.AND, one, boolExp(true)).typecheck(new MyDictionary<>()));
        assertEquals("first operand of (1 and true) is not a boolean", first.getMessage());
        var second = assertThrows(TypeCheckException.class,
                () -> new LogicExp(LogicOp.OR, boolExp(true), one).typecheck(new MyDictionary<>()));
        assertEquals("second operand of (true or 1) is not a boolean", second.getMessage());
    }
}
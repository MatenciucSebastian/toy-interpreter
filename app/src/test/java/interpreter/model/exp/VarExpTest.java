package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VarExpTest {
    private IDictionary<String, IValue> symTable;
    private final IHeap heap = new MyHeap();

    @BeforeEach
    void setUp() {
        symTable = new MyDictionary<>();
    }

    @Test
    void retrievesDefinedVariable() throws MyException {
        symTable.put("x", new IntValue(5));
        IExp e = new VarExp("x");
        assertEquals(new IntValue(5), e.eval(symTable, heap));
    }

    @Test
    void undefinedVariableThrows() {
        IExp e = new VarExp("missingVar");
        var ex = assertThrows(ExpressionException.class, () -> e.eval(symTable, heap));
        assertTrue(ex.getMessage().contains("not defined"));
    }

    @Test
    void aVariableHasItsDeclaredType() throws MyException {
        IDictionary<String, IType> typeEnv = new MyDictionary<>();
        typeEnv.put("x", new IntType());
        typeEnv.put("a", new RefType(new IntType()));
        assertEquals(new IntType(), new VarExp("x").typecheck(typeEnv));
        assertEquals(new RefType(new IntType()), new VarExp("a").typecheck(typeEnv));
    }

    @Test
    void theTypeCheckerRejectsAnUndeclaredVariable() {
        var ex = assertThrows(TypeCheckException.class, () -> new VarExp("x").typecheck(new MyDictionary<>()));
        assertEquals("variable x is not declared", ex.getMessage());
    }
}
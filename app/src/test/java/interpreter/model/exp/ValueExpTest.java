package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.model.adt.MyDictionary;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.type.StringType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValueExpTest {
    private static IType typeOf(IValue value) throws MyException {
        return new ValueExp(value).typecheck(new MyDictionary<>());
    }

    @Test
    void aValueHasItsOwnType() throws MyException {
        assertEquals(new IntType(), typeOf(new IntValue(5)));
        assertEquals(new BoolType(), typeOf(new BoolValue(true)));
        assertEquals(new StringType(), typeOf(new StringValue("test.in")));
        assertEquals(new RefType(new IntType()), typeOf(new RefValue(1, new IntType())));
    }
}

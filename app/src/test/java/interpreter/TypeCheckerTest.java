package interpreter;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.stmt.IStmt;
import interpreter.model.type.IType;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** The type checker on whole programs; the rule of each statement is tested in its own test class. */
class TypeCheckerTest {
    private static IDictionary<String, IType> emptyEnv() { return new MyDictionary<>(); }

    private static void assertRejected(String message, IStmt program) {
        var ex = assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
        assertEquals(message, ex.getMessage());
    }

    @Test
    void examples1To11AreWellTyped() throws MyException {
        var programs = List.of(Examples.EX1, Examples.EX2, Examples.EX3, Examples.EX4, Examples.EX5, Examples.EX6,
                Examples.EX7, Examples.EX8, Examples.EX9, Examples.EX10, Examples.EX11);
        for (IStmt program : programs)
            program.typecheck(emptyEnv());              // must not throw
    }

    @Test
    void assignmentOfTheWrongTypeIsRejected() {
        assertRejected("assignment v=true: the variable has type int, the expression has type bool", Examples.EX12);
    }

    @Test
    void newWithAnExpressionOfTheWrongTypeIsRejected() {
        assertRejected("new: the variable has type Ref(int), the expression has type bool", Examples.EX13);
    }

    @Test
    void whileWithAnIntegerConditionIsRejected() {
        assertRejected("the condition of (while (v) print(v)) is not a boolean", Examples.EX14);
    }

    @Test
    void readHeapOfAnIntegerIsRejected() {
        assertRejected("the argument of rH(v) is not a reference", Examples.EX15);
    }

    @Test
    void aVariableDeclaredInABranchIsUnknownAfterTheIf() {
        assertRejected("variable x is not declared", Examples.EX16);
    }

    @Test
    void aVariableDeclaredInAForkIsUnknownAfterIt() {
        assertRejected("variable w is not declared", Examples.EX17);
    }

    @Test
    void anErrorInABranchThatIsNeverExecutedIsFound() {
        assertRejected("first operand of (true + 1) is not an integer", Examples.EX18);
    }
}

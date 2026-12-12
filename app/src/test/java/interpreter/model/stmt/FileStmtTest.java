package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.type.IType;
import interpreter.model.type.StringType;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class FileStmtTest {
    @TempDir
    Path dir;

    private PrgState state;
    private StringValue fileName;
    private ValueExp file;

    @BeforeEach
    void setUp() throws Exception {
        file = fileWith("numbers.in", "15\n50\n");
        fileName = (StringValue) file.value();
        state = PrgState.of(new NopStmt());
        new VarDeclStmt("x", new IntType()).execute(state);
    }

    @AfterEach
    void closeTheFilesLeftOpen() throws IOException {
        for (BufferedReader reader : state.getFileTable().toMap().values())
            reader.close();
    }

    private ValueExp fileWith(String name, String content) throws IOException {
        Path f = dir.resolve(name);
        Files.writeString(f, content);
        return new ValueExp(new StringValue(f.toString()));
    }

    private int x() throws MyException {
        return ((IntValue) state.getSymTable().lookup("x")).val();
    }

    @Test
    void openAddsTheFileToTheFileTable() throws MyException {
        new OpenRFileStmt(file).execute(state);
        assertTrue(state.getFileTable().isDefined(fileName));
    }

    @Test
    void openWithANonStringExpressionThrows() {
        IStmt open = new OpenRFileStmt(new ValueExp(new IntValue(1)));
        var ex = assertThrows(StatementException.class, () -> open.execute(state));
        assertTrue(ex.getMessage().contains("is not a string"));
    }

    @Test
    void openingTheSameFileTwiceThrows() throws MyException {
        new OpenRFileStmt(file).execute(state);
        var ex = assertThrows(StatementException.class, () -> new OpenRFileStmt(file).execute(state));
        assertTrue(ex.getMessage().contains("already open"));
    }

    @Test
    void openingAMissingFileThrows() {
        IStmt open = new OpenRFileStmt(new ValueExp(new StringValue(dir.resolve("missing.in").toString())));
        var ex = assertThrows(StatementException.class, () -> open.execute(state));
        assertTrue(ex.getMessage().contains("cannot open"));
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void readGivesTheNumbersInOrderThenZeroAtTheEndOfTheFile() throws MyException {
        new OpenRFileStmt(file).execute(state);
        IStmt read = new ReadFileStmt(file, "x");
        read.execute(state);
        assertEquals(15, x());
        read.execute(state);
        assertEquals(50, x());
        read.execute(state);
        assertEquals(0, x());
    }

    @Test
    void readIgnoresTheSpacesAroundTheNumber() throws Exception {
        ValueExp spaces = fileWith("spaces.in", "  42  \n");
        new OpenRFileStmt(spaces).execute(state);
        new ReadFileStmt(spaces, "x").execute(state);
        assertEquals(42, x());
    }

    @Test
    void readIntoAnUndeclaredVariableThrows() throws MyException {
        new OpenRFileStmt(file).execute(state);
        var ex = assertThrows(StatementException.class, () -> new ReadFileStmt(file, "y").execute(state));
        assertTrue(ex.getMessage().contains("not declared"));
    }

    @Test
    void readIntoANonIntVariableThrows() throws MyException {
        new VarDeclStmt("b", new BoolType()).execute(state);
        new OpenRFileStmt(file).execute(state);
        var ex = assertThrows(StatementException.class, () -> new ReadFileStmt(file, "b").execute(state));
        assertTrue(ex.getMessage().contains("not of type int"));
    }

    @Test
    void readWithANonStringExpressionThrows() {
        IStmt read = new ReadFileStmt(new ValueExp(new IntValue(1)), "x");
        var ex = assertThrows(StatementException.class, () -> read.execute(state));
        assertTrue(ex.getMessage().contains("is not a string"));
    }

    @Test
    void readFromAFileThatIsNotOpenThrows() {
        var ex = assertThrows(StatementException.class, () -> new ReadFileStmt(file, "x").execute(state));
        assertTrue(ex.getMessage().contains("is not open"));
    }

    @Test
    void readingALineThatIsNotAnIntegerThrows() throws Exception {
        ValueExp text = fileWith("text.in", "abc\n");
        new OpenRFileStmt(text).execute(state);
        var ex = assertThrows(StatementException.class, () -> new ReadFileStmt(text, "x").execute(state));
        assertTrue(ex.getMessage().contains("is not an integer"));
    }

    @Test
    void closeRemovesTheFileFromTheFileTable() throws MyException {
        new OpenRFileStmt(file).execute(state);
        new CloseRFileStmt(file).execute(state);
        assertFalse(state.getFileTable().isDefined(fileName));
    }

    @Test
    void closingAFileThatIsNotOpenThrows() {
        var ex = assertThrows(StatementException.class, () -> new CloseRFileStmt(file).execute(state));
        assertTrue(ex.getMessage().contains("is not open"));
    }

    @Test
    void closeWithANonStringExpressionThrows() {
        IStmt close = new CloseRFileStmt(new ValueExp(new IntValue(1)));
        var ex = assertThrows(StatementException.class, () -> close.execute(state));
        assertTrue(ex.getMessage().contains("is not a string"));
    }

    @Test
    void aClosedFileCannotBeReadAndIsReadFromTheStartWhenOpenedAgain() throws MyException {
        new OpenRFileStmt(file).execute(state);
        new ReadFileStmt(file, "x").execute(state);
        new CloseRFileStmt(file).execute(state);
        assertThrows(StatementException.class, () -> new ReadFileStmt(file, "x").execute(state));

        new OpenRFileStmt(file).execute(state);
        new ReadFileStmt(file, "x").execute(state);
        assertEquals(15, x());
    }

    @Test
    void toStringGivesTheStatementsInTheirUsualForm() {
        var varf = new VarExp("varf");
        assertEquals("openRFile(varf)", new OpenRFileStmt(varf).toString());
        assertEquals("readFile(varf, varc)", new ReadFileStmt(varf, "varc").toString());
        assertEquals("closeRFile(varf)", new CloseRFileStmt(varf).toString());
    }

    // typecheck: the file name is a string, the variable of readFile is an int

    private static IDictionary<String, IType> typeEnv() throws MyException {
        IDictionary<String, IType> typeEnv = new MyDictionary<>();
        typeEnv.put("varf", new StringType());
        typeEnv.put("varc", new IntType());
        return typeEnv;
    }

    private static String rejectionOf(IStmt stmt) {
        return assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv())).getMessage();
    }

    @Test
    void typecheckAcceptsAStringFileNameAndAnIntVariable() throws MyException {
        var varf = new VarExp("varf");
        for (IStmt stmt : List.of(new OpenRFileStmt(varf), new ReadFileStmt(varf, "varc"), new CloseRFileStmt(varf)))
            assertEquals(typeEnv().toMap(), stmt.typecheck(typeEnv()).toMap());
    }

    @Test
    void typecheckRejectsAFileNameThatIsNotAString() {
        var varc = new VarExp("varc");
        assertEquals("openRFile: varc is not a string", rejectionOf(new OpenRFileStmt(varc)));
        assertEquals("readFile: varc is not a string", rejectionOf(new ReadFileStmt(varc, "varc")));
        assertEquals("closeRFile: varc is not a string", rejectionOf(new CloseRFileStmt(varc)));
    }

    @Test
    void typecheckRejectsReadFileIntoAVariableThatIsNotAnInt() {
        assertEquals("readFile: variable varf is not of type int",
                rejectionOf(new ReadFileStmt(new VarExp("varf"), "varf")));
        assertEquals("readFile: variable y is not declared",
                rejectionOf(new ReadFileStmt(new VarExp("varf"), "y")));
    }
}

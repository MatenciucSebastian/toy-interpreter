package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ExecuteResultTest {
    @TempDir
    Path dir;

    @Test
    void everyStatementOfTheExamplesReturnsAnEmptyOptional() throws Exception {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        // together the examples use every statement
        List<IStmt> programs = List.of(Examples.EX1, Examples.EX2, Examples.EX3, Examples.fileExample(in.toString()),
                Examples.EX5, Examples.EX6, Examples.EX7, Examples.EX8, Examples.EX9, Examples.EX10);
        for (IStmt program : programs) {
            PrgState state = PrgState.of(program);
            while (!state.getExeStack().isEmpty()) assertTrue(state.getExeStack().pop().execute(state).isEmpty());
        }
    }
}

package interpreter.repository;

import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {
    @TempDir
    Path dir;

    private static long countStates(String log) {
        return log.lines().filter("ExeStack:"::equals).count();
    }

    @Test
    void getPrgListReturnsTheInitialState() {
        PrgState state = PrgState.of(new NopStmt());
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        assertEquals(List.of(state), repo.getPrgList());
    }

    @Test
    void theListIsCopiedWhenItIsReadAndWhenItIsSet() {
        PrgState first = PrgState.of(new NopStmt()), second = PrgState.of(new NopStmt());
        var repo = new Repository(first, dir.resolve("log.txt").toString());

        repo.getPrgList().add(second);                  // changing the returned list changes nothing
        assertEquals(List.of(first), repo.getPrgList());

        List<PrgState> list = new ArrayList<>(List.of(second));
        repo.setPrgList(list);
        list.clear();                                   // neither does changing the list that was set
        assertEquals(List.of(second), repo.getPrgList());
    }

    @Test
    void logPrgStateExecWritesTheGivenStateToTheLogFile() throws Exception {
        Path log = dir.resolve("log.txt");
        PrgState state = PrgState.of(new NopStmt());
        new Repository(PrgState.of(new NopStmt()), log.toString()).logPrgStateExec(state);

        String content = Files.readString(log);
        assertTrue(content.startsWith(state.toLogString()));
        assertEquals(1, countStates(content));
    }

    @Test
    void logPrgStateExecAppendsInsteadOfOverwriting() throws Exception {
        Path log = dir.resolve("log.txt");
        PrgState state = PrgState.of(new NopStmt());
        var repo = new Repository(state, log.toString());
        repo.logPrgStateExec(state);
        repo.logPrgStateExec(state);
        assertEquals(2, countStates(Files.readString(log)));
    }

    @Test
    void logToAPathThatCannotBeWrittenThrows() {
        PrgState state = PrgState.of(new NopStmt());
        var repo = new Repository(state, dir.toString());
        var ex = assertThrows(RepositoryException.class, () -> repo.logPrgStateExec(state));
        assertTrue(ex.getMessage().contains("cannot write the log file"));
    }
}

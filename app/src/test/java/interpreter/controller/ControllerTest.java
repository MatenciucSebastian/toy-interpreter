package interpreter.controller;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.AssignStmt;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws Exception {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        return state;
    }

    @Test
    void example1PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX1);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2PrintsEighteen() throws Exception {
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void example3PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX3);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void logFileContainsTheFiveSectionsInOrder() throws Exception {
        run(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));
        int a = log.indexOf("ExeStack:"), b = log.indexOf("SymTable:"),
                c = log.indexOf("Out:"), d = log.indexOf("FileTable:"), e = log.indexOf("Heap:");
        assertTrue(0 <= a && a < b && b < c && c < d && d < e);
    }

    @Test
    void logFileHasTheStateBeforeAndAfterEveryStep() throws Exception {
        run(Examples.EX1);   // 5 steps of one thread
        String log = Files.readString(dir.resolve("log.txt"));
        assertEquals(2 * 5, log.lines().filter("ExeStack:"::equals).count());
    }

    @Test
    void theGarbageCollectorRunsBeforeEveryStep() throws Exception {
        // Ref int v; new(v, 20); new(v, 30); nop - location 1 is garbage after the second new
        IStmt program = new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                        new CompStmt(new NewStmt("v", new ValueExp(new IntValue(30))), new NopStmt())));
        PrgState state = run(program);
        assertEquals(Map.of(2, new IntValue(30)), state.getHeap().getContent());
    }

    @Test
    void removeCompletedPrgKeepsOnlyTheRunningStates() throws Exception {
        PrgState running = PrgState.of(new NopStmt()), completed = PrgState.of(new NopStmt());
        completed.getExeStack().pop();
        var controller = new Controller(new Repository(running, dir.resolve("log.txt").toString()), false);
        assertEquals(List.of(running), controller.removeCompletedPrg(List.of(completed, running)));
    }

    @Test
    void aForkedProgramRunsBothThreads() throws Exception {
        // int v; v = 1; fork(print(v)); print(2)
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(1))),
                        new CompStmt(new ForkStmt(new PrintStmt(new VarExp("v"))),
                                new PrintStmt(new ValueExp(new IntValue(2))))));
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();

        assertEquals(2, repo.getPrgList().size());
        assertTrue(repo.getPrgList().stream().noneMatch(PrgState::isNotCompleted));
        // the two prints can be in either order
        assertEquals(Map.of(new IntValue(1), 1L, new IntValue(2), 1L),
                state.getOut().toList().stream().collect(Collectors.groupingBy(v -> v,
                        Collectors.counting())));
    }

    @Test
    void theGarbageCollectorKeepsALocationReachableOnlyFromAChildThread() throws Exception {
        // Ref int a; fork(new(a, 5); nop; print(rH(a))); nop; nop; nop; nop; nop; nop; nop
        // main never gets a reference to the new location, and it keeps running while the child uses it
        IStmt child = new CompStmt(new NewStmt("a", new ValueExp(new IntValue(5))),
                new CompStmt(new NopStmt(), new PrintStmt(new ReadHeapExp(new VarExp("a")))));
        IStmt nops = new NopStmt();
        for (int i = 0; i < 6; i++) nops = new CompStmt(new NopStmt(), nops);
        PrgState state = PrgState.of(new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
                new CompStmt(new ForkStmt(child), nops)));
        new Controller(new Repository(state, dir.resolve("log.txt").toString()), false).allStep();

        assertEquals(List.of(new IntValue(5)), state.getOut().toList());
    }

    @Test
    void anErrorInAThreadReachesTheCallerAsTheOriginalException() {
        PrgState state = PrgState.of(new AssignStmt("x", new ValueExp(new IntValue(1))));   // x is not declared
        var controller = new Controller(new Repository(state, dir.resolve("log.txt").toString()), false);
        var ex = assertThrows(StatementException.class, controller::allStep);
        assertTrue(ex.getMessage().contains("was not declared"));
    }
}

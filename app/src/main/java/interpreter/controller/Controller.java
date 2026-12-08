package interpreter.controller;
import interpreter.repository.IRepository;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.exceptions.MyException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;
    private ExecutorService executor;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {
        return inPrgList.stream().filter(PrgState::isNotCompleted).collect(Collectors.toList());   // a mutable list
    }

    void oneStepForAllPrg(List<PrgState> prgList) throws MyException, InterruptedException {
        for (PrgState prg : prgList) repo.logPrgStateExec(prg);             // before the step
        List<Callable<Optional<PrgState>>> callList = prgList.stream()
                .map(p -> (Callable<Optional<PrgState>>) p::oneStep).toList();
        List<PrgState> newPrgList = new ArrayList<>();
        for (Future<Optional<PrgState>> future : executor.invokeAll(callList)) {
            try {
                future.get().ifPresent(newPrgList::add);                    // a new thread?
            } catch (ExecutionException e) {                                // a statement failed
                if (e.getCause() instanceof MyException me) throw me;
                throw new MyException("unexpected error: " + e.getCause());
            }
        }
        prgList.addAll(newPrgList);                                         // they run from the next round
        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);                                      // after the step
            display(prg);
        }
        repo.setPrgList(prgList);
    }

    public void allStep() throws MyException, InterruptedException {
        executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
            prgList.forEach(this::display);
            while (!prgList.isEmpty()) {
                collectGarbage(prgList);
                oneStepForAllPrg(prgList);
                prgList = removeCompletedPrg(repo.getPrgList());
            }
        } finally {
            executor.shutdownNow();                                         // also after an error
        }
    }

    // the roots are the SymTables of all the threads; the heap is shared
    private void collectGarbage(List<PrgState> prgList) {
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(prgList.stream()
                .flatMap(p -> p.getSymTable().toMap().values().stream()).toList());
        IHeap heap = prgList.getFirst().getHeap();
        heap.setContent(GarbageCollector.safeGarbageCollector(roots, heap.getContent()));
    }

    private void display(PrgState prg) {
        if (displayFlag) System.out.println(prg);
    }
}

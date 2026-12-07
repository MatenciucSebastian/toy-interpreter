package interpreter.controller;
import interpreter.repository.IRepository;
import interpreter.model.PrgState;
import interpreter.exceptions.MyException;

public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public void allStep() throws MyException {
        PrgState prg = repo.getPrgList().getFirst();
        repo.logPrgStateExec(prg);
        display(prg);
        while (!prg.getExeStack().isEmpty()) {
            prg.oneStep();
            repo.logPrgStateExec(prg);                 // before the garbage collection
            prg.getHeap().setContent(GarbageCollector.safeGarbageCollector(
                    GarbageCollector.getAddrFromSymTable(prg.getSymTable().toMap().values()),
                    prg.getHeap().getContent()));
            repo.logPrgStateExec(prg);                 // after the garbage collection
            display(prg);
        }
    }

    private void display(PrgState prg) {
        if (displayFlag) System.out.println(prg);
    }
}
package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import static org.junit.jupiter.api.Assertions.*;

class MyHeapConcurrencyTest {
    @Test
    void concurrentAllocationsGetDistinctAddresses() {
        IHeap heap = new MyHeap();
        try (ExecutorService pool = Executors.newFixedThreadPool(8)) {
            for (int i = 0; i < 10_000; i++) pool.submit(() -> heap.allocate(new IntValue(1)));
        }                                               // close() waits for all the tasks
        // two allocations with the same address would leave fewer entries
        assertEquals(10_000, heap.getContent().size());
    }
}

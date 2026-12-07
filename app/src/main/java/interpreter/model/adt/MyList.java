package interpreter.model.adt;
import interpreter.exceptions.ADTException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MyList<T> implements IList<T> {
    private final List<T> list = new ArrayList<>();

    @Override public synchronized void add(T v) { list.add(v); }

    @Override public synchronized T get(int index) throws ADTException {
        if (index < 0 || index >= list.size()) throw new ADTException("Index out of bounds");
        return list.get(index);
    }

    @Override public synchronized List<T> toList() {
        return Collections.unmodifiableList(new ArrayList<>(list));
    }

    @Override public synchronized int size() { return list.size(); }
    @Override public synchronized String toString() { return list.toString(); }
}
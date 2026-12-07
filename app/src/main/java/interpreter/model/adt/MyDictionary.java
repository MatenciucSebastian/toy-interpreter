package interpreter.model.adt;
import interpreter.exceptions.ADTException;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> map = new HashMap<>();

    @Override public synchronized boolean isDefined(K key) { return map.containsKey(key); }

    @Override public synchronized V lookup(K key) throws ADTException {
        if (!isDefined(key)) throw new ADTException("Key " + key + " not found");
        return map.get(key);
    }

    @Override public synchronized void put(K key, V value) throws ADTException {
        if (isDefined(key)) throw new ADTException("Key " + key + " already exists");
        map.put(key, value);
    }

    @Override public synchronized void update(K key, V value) throws ADTException {
        if (!isDefined(key)) throw new ADTException("Key " + key + " not found to update");
        map.put(key, value);
    }

    @Override public synchronized void remove(K key) throws ADTException {
        if (!isDefined(key)) throw new ADTException("Key " + key + " not found to remove");
        map.remove(key);
    }

    @Override public synchronized Map<K, V> toMap() {
        return Collections.unmodifiableMap(new HashMap<>(map));
    }

    @Override public synchronized IDictionary<K, V> copy() {
        var copy = new MyDictionary<K, V>();
        copy.map.putAll(map);
        return copy;
    }

    @Override public synchronized String toString() { return map.toString(); }
}
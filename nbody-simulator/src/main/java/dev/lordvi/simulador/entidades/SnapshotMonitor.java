package dev.lordvi.simulador.entidades;

import dev.lordvi.simulador.interfaces.IObserver;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class SnapshotMonitor<T> {
    private final List<IObserver<T>> observers;
    private volatile T snapshot;

    public SnapshotMonitor() {
        observers = new CopyOnWriteArrayList<>();
    }

    private void notificarObservadores(T snap) {
        for (IObserver<T> o : observers) {
            o.onChange(snap);
        }
    }

    public void subscribe(IObserver<T> newObs) {
        observers.add(newObs);
    }

    public void push(T newSnap) {
        this.snapshot = newSnap;
        notificarObservadores(newSnap);
    }

    public T getSnapshot() {
        return snapshot;
    }
}

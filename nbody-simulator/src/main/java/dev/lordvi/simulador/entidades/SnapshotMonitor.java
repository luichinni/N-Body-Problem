package dev.lordvi.simulador.entidades;

import dev.lordvi.simulador.interfaces.IObserver;

import java.util.ArrayList;
import java.util.List;

public class SnapshotMonitor<T> {
    private List<IObserver<T>> observers;
    private T snapshot;

    public SnapshotMonitor() {
        observers = new ArrayList<>();
    }

    private void notificarObservadores() {
        observers.forEach(o -> o.onChange(snapshot));
    }

    public void subscribe(IObserver<T> newObs) {
        synchronized (this) {
            observers.add(newObs);
        }
    }

    public void push(T newSnap) {
        synchronized (this) {
            snapshot = newSnap;
            notificarObservadores();
        }
    }

    public T getSnapshot() {
        return snapshot;
    }
}

package dev.lordvi.viejoborrar;

import dev.lordvi.simulador.interfaces.IObserver;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Signal<T> {
    private volatile T value; // asegura que todos los threads tengan el ultimo valor escrito
    private final List<IObserver<T>> observers = new CopyOnWriteArrayList<>(); // lista thread safe

    public void subscribe(IObserver<T> observer){
        observers.add(observer);
    }

    public void set(T newValue){
        this.value = newValue;
        notifyObservers(newValue);
    }

    public T get() {
        return value;
    }

    public void notifyObservers(T value) {
        for(IObserver<T> obs : observers) {
            obs.onChange(value);
        }
    }

}
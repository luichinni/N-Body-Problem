package dev.lordvi.simulador.interfaces;

public interface IObserver<T> {
    void onChange(T value);
}

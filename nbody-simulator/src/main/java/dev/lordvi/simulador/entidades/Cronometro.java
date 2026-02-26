package dev.lordvi.simulador.entidades;

public class Cronometro {
    private int cantProcesos;
    private long tiempo;

    private long start = 0, end = 0;

    public Cronometro(int cantProcesos) {
        this.cantProcesos = cantProcesos;
    }

    public void start() {
        start = System.nanoTime();
    }

    public void stop() {
        end = System.nanoTime();
        tiempo = (end - start) / 1_000_000;
    }

    public long getTimeMS() {
        return tiempo;
    }

    public int getCantProcesos() {
        return cantProcesos;
    }
}

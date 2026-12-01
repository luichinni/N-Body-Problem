package dev.lordvi.simulador.entidades;

public class Cronometro {
    private int cantProcesos;
    private double tiempoMs;

    private long start = 0, end = 0;

    public Cronometro(int cantProcesos) {
        this.cantProcesos = cantProcesos;
    }

    public void start() {
        start = System.nanoTime();
    }

    public void stop() {
        end = System.nanoTime();
        tiempoMs = (end - start) / 1_000_000.0;
    }

    public double getTimeMS() {
        return tiempoMs;
    }

    public int getCantProcesos() {
        return cantProcesos;
    }
}

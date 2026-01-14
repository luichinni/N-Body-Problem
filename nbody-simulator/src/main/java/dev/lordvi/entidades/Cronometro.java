package dev.lordvi.entidades;

public class Cronometro {

    private int _cantProcesos;
    private long _tiempo;

    // espera tiempo en ms
    public Cronometro(int P, long tiempo) {
        this._cantProcesos = P;
        this._tiempo = tiempo;
    }

    public int getCantProcesos() {
        return _cantProcesos;
    }

    public long getTiempoMS() {
        return _tiempo;
    }
}

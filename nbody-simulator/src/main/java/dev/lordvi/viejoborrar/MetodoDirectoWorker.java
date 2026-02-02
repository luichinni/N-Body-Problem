package dev.lordvi.viejoborrar;

import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.interfaces.IObserver;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;

public class MetodoDirectoWorker extends Thread {
    private static Semaphore s_fin = new Semaphore(1);
    private static CyclicBarrier s_barrera;
    private static Cuerpo[] s_actual;
    private static Cuerpo[] s_siguiente;

    private static Signal<Cuerpo[]> observer;

    public static void setup(int P, Cuerpo[] cuerpos) throws Exception {
        s_barrera = new CyclicBarrier(P);
        s_actual = cuerpos;
        s_siguiente = new Cuerpo[cuerpos.length];
        if (cuerpos.length == 0) throw new Exception("No se puede simular sin cuerpos para calcular");
    }

    private int _duracion, _paso, _idxIni, _idxFin;

    public MetodoDirectoWorker(int duracion, int paso, int idxIni, int idxFin) throws Exception {
        if (s_actual == null) throw new Exception("No se puede simular sin cuerpos para calcular");
        this._idxIni = idxIni;
        this._idxFin = idxFin;
        this._duracion = duracion;
        this._paso = paso;
    }

    public static void subscribe(IObserver<Cuerpo[]> obs){
        if (observer == null) observer = new Signal<>();

        observer.subscribe(obs);
    }

    public static void notificarSnapshot(Cuerpo[] snap) {
        observer.notifyObservers(snap);
    }

    private static volatile boolean stopped = false;
    private static volatile boolean paused = false;

    private static final Object LOCK = new Object();

    public static void requestStop() {
        stopped = true;
        requestResume();
    }

    public static void requestPause() {
        paused = true;
    }

    public static void requestResume(){
        synchronized (LOCK) {
            paused = false;
            LOCK.notifyAll();
        }
    }

    @Override
    public void run() {
        for (int tiempo = 0; tiempo <= this._duracion; tiempo += this._paso) {
            for (int idxAct = _idxIni; idxAct <= _idxFin; idxAct++) {
                synchronized (LOCK) {
                    if (stopped) return;
                    while(paused){
                        try {
                            LOCK.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                }

                s_siguiente[idxAct] = s_actual[idxAct].clonar();
                for (Cuerpo cuerpo : s_actual) {
                    s_siguiente[idxAct].addFuerza(s_actual[idxAct].fuerzaEntre(cuerpo));
                }
                s_siguiente[idxAct].calcularAceleracion();
                s_siguiente[idxAct].calcularVelocidad(this._paso);
                s_siguiente[idxAct].calcularPosicion(this._paso);
            }
            try {
                s_fin.acquire();

                if (s_barrera.getNumberWaiting() == s_barrera.getParties()-1) {
                    notificarSnapshot(s_actual);
                    s_actual = s_siguiente;
                    s_siguiente = new Cuerpo[s_actual.length];
                }

                s_fin.release();
                s_barrera.await();
            } catch (InterruptedException | BrokenBarrierException e) {
                throw new RuntimeException(e);
            }
        }
    }
}

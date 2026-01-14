package dev.lordvi.estrategias;

import dev.lordvi.entidades.Cuerpo;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicReference;

public class MetodoDirectoWorker extends Thread{
    private static Semaphore s_fin = new Semaphore(1);
    private static CyclicBarrier s_barrera;
    private static Cuerpo[] s_actual;
    private static Cuerpo[] s_siguiente;
    private static AtomicReference<Cuerpo[]> s_snapshot;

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

    public static Cuerpo[] getSnapshot() {
        return s_snapshot.get();
    }

    @Override
    public void run() {
        for (int tiempo = 0; tiempo <= this._duracion; tiempo += this._paso) {
            for (int idxAct = _idxIni; idxAct <= _idxFin; idxAct++) {
                s_siguiente[idxAct] = s_actual[idxAct].clonar();
                for (int j = 0; j < s_actual.length; j++) {
                    s_siguiente[idxAct].addFuerza(s_actual[idxAct].fuerzaEntre(s_actual[j]));
                }
                s_siguiente[idxAct].calcularAceleracion();
                s_siguiente[idxAct].calcularVelocidad(this._paso);
                s_siguiente[idxAct].calcularPosicion(this._paso);
            }
            try {
                s_fin.acquire();

                if (s_barrera.getNumberWaiting() == s_barrera.getParties()-1) {
                    s_snapshot.set(s_actual);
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

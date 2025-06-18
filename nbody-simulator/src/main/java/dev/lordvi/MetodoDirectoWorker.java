package dev.lordvi;

import java.util.List;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;

public class MetodoDirectoWorker extends Thread{
    private static Semaphore fin = new Semaphore(1);
    private static CyclicBarrier barrera;
    private static Cuerpo[] actual;
    private static Cuerpo[] siguiente;
    private static int esperando = 0;
    private static String[] tiempos;

    public static void setup(int P, Cuerpo[] cuerpos) {
        barrera = new CyclicBarrier(P);
        actual = cuerpos;
        siguiente = new Cuerpo[cuerpos.length];
    }

    private int duracion, paso, idxIni, idxFin;

    public MetodoDirectoWorker(int idxIni, int idxFin, int duracion, int paso) throws Exception {
        if (actual == null) throw new Exception("No se puede simular sin cuerpos que calcular");
        this.idxIni = idxIni;
        this.idxFin = idxFin;
        this.duracion = duracion;
        this.paso = paso;
    }

    @Override
    public void run() {
        long start = System.nanoTime();
        for (int tiempo = 0; tiempo <= this.duracion; tiempo += this.paso) {
            for (int idxAct = idxIni; idxAct <= idxFin; idxAct++) {
                siguiente[idxAct] = actual[idxAct].clonar();
                for (int j = 0; j < actual.length; j++) {
                    siguiente[idxAct].addFuerza(actual[idxAct].fuerzaEntre(actual[j]));
                }
                siguiente[idxAct].calcularAceleracion();
                siguiente[idxAct].calcularVelocidad(this.paso);
                siguiente[idxAct].calcularPosicion(this.paso);
            }
            try {
                fin.acquire();
                if (esperando == barrera.getParties()-1) {
                    actual = siguiente;
                    siguiente = new Cuerpo[actual.length];
                    esperando = 0;
                } else {
                    esperando++;
                }
                fin.release();
                barrera.await();
            } catch (InterruptedException | BrokenBarrierException e) {
                throw new RuntimeException(e);
            }
        }
    }
}

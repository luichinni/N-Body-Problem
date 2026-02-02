package dev.lordvi.simulador.estrategias.metododirecto.bloques;

import dev.lordvi.simulador.entidades.AlgoritmoSimulador;
import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.entidades.Vector2;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;

public class MDBloqueWorker extends Thread{
    private AlgoritmoSimulador context;
    private int idxIni, idxFin, duracion, delta;

    private static Semaphore s_fin = new Semaphore(1);

    private static CyclicBarrier s_barrera;
    private static Vector2[][] s_fuerzas; // matriz thread safe segun lo que sé

    public MDBloqueWorker(AlgoritmoSimulador context, int idxIni, int idxFin, int duracion, int delta) {
        this.context = context;
        this.idxIni = idxIni;
        this.idxFin = idxFin;
        this.duracion = duracion;
        this.delta = delta;
    }

    public static void setWaitBarrier(int maxP) {
        s_barrera = new CyclicBarrier(maxP);
    }

    public static void setMatrixSize(int c) {
        s_fuerzas = new Vector2[c][c];
        for (int i = 0; i < c*c; i++) {
            s_fuerzas[i%c][i/c] = new Vector2(0, 0);
        }
    }

    @Override
    public void run() {
        int tiempo = 0;
        do {
            CalcularFuerzas();
            esperarBarrera();
            CalcularCuerpos();
            notificarSnapshot();
            esperarBarrera();
            tiempo += delta;
            comprobarPausa();
        } while(!context.isStopped() && tiempo < duracion);
    }

    private void CalcularFuerzas() {
        int idx = idxIni;
        Cuerpo[] cuerpos = context.getCuerpos();
        while (!context.isStopped() && idx <= idxFin) {
            for (int i = idx + 1; i < cuerpos.length; i++) {
                s_fuerzas[i][idx] = cuerpos[i].fuerzaEntre(cuerpos[idx]);
                s_fuerzas[idx][i] = s_fuerzas[i][idx];
            }
            idx++;
        }
    }

    private void CalcularCuerpos() {
        int idx = idxIni;
        Cuerpo[] cuerpos = context.getCuerpos();
        while (!context.isStopped()) {
            Vector2 f_neta = new Vector2(0, 0);
            for (int i = 0; i < cuerpos.length; i++) {
                f_neta = f_neta.add(s_fuerzas[idx][i]);
            }

            Cuerpo newCuerpo = cuerpos[idx].clonar();
            newCuerpo.setFuerza(f_neta);
            newCuerpo.calcularAceleracion();
            newCuerpo.calcularVelocidad(delta);
            newCuerpo.calcularPosicion(delta);

            context.setCuerpo(idx, newCuerpo);
            idx++;
        }
    }

    private void comprobarPausa(){
        if (context.isPaused()) {
            Object lock = context.getPauseLock();
            synchronized (lock) {
                try {
                    while (context.isPaused()) {
                        lock.wait();
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e.getMessage());
                }
            }
        }
    }

    private void notificarSnapshot() {
        try {
            s_fin.acquire();

            if ((s_barrera.getParties() - s_barrera.getNumberWaiting()) == 1)
                context.notificarPaso();

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            s_fin.release();
        }
    }

    private void esperarBarrera() {
        try {
            s_barrera.await();
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
    }
}

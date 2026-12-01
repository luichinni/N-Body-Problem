package dev.lordvi.simulador.estrategias.metododirecto.bloques;

import dev.lordvi.simulador.entidades.AlgoritmoSimulador;
import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.entidades.Vector2;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

public class MDBloqueWorker extends Thread {
    private final AlgoritmoSimulador context;
    private final int idxIni, idxFin, duracion, delta;
    private final CyclicBarrier barreraFuerzas;
    private final CyclicBarrier barreraCuerpos;
    private final double[][] fuerzasX;
    private final double[][] fuerzasY;

    public MDBloqueWorker(
            AlgoritmoSimulador context,
            int idxIni,
            int idxFin,
            int duracion,
            int delta,
            CyclicBarrier barreraFuerzas,
            CyclicBarrier barreraCuerpos,
            double[][] fuerzasX,
            double[][] fuerzasY) {
        this.context = context;
        this.idxIni = idxIni;
        this.idxFin = idxFin;
        this.duracion = duracion;
        this.delta = delta;
        this.barreraFuerzas = barreraFuerzas;
        this.barreraCuerpos = barreraCuerpos;
        this.fuerzasX = fuerzasX;
        this.fuerzasY = fuerzasY;
    }

    @Override
    public void run() {
        int tiempo = 0;
        while (!context.isStopped() && tiempo < duracion) {
            calcularFuerzas();
            if (!esperarBarrera(barreraFuerzas)) {
                break;
            }
            calcularCuerpos();
            if (!esperarBarrera(barreraCuerpos)) {
                break;
            }
            tiempo += delta;
            if (!comprobarPausa()) {
                break;
            }
        }
    }

    private void calcularFuerzas() {
        Cuerpo[] cuerpos = context.getCuerpos();
        int n = cuerpos.length;
        for (int idx = idxIni; idx <= idxFin; idx++) {
            Cuerpo cIdx = cuerpos[idx];
            for (int i = idx + 1; i < n; i++) {
                // Fuerza ejercida sobre cuerpos[i] por cuerpos[idx]
                Vector2 f = cuerpos[i].fuerzaEntre(cIdx);
                fuerzasX[i][idx] = f.x;
                fuerzasY[i][idx] = f.y;
                // 3ra Ley de Newton: acción y reacción (misma magnitud, sentido opuesto)
                fuerzasX[idx][i] = -f.x;
                fuerzasY[idx][i] = -f.y;
            }
        }
    }

    private void calcularCuerpos() {
        Cuerpo[] cuerpos = context.getCuerpos();
        int n = cuerpos.length;
        for (int idx = idxIni; idx <= idxFin; idx++) {
            double fx = 0.0;
            double fy = 0.0;
            double[] filaX = fuerzasX[idx];
            double[] filaY = fuerzasY[idx];
            for (int i = 0; i < n; i++) {
                fx += filaX[i];
                fy += filaY[i];
            }

            Cuerpo newCuerpo = cuerpos[idx].clonar();
            newCuerpo.setFuerza(new Vector2(fx, fy));
            newCuerpo.calcularAceleracion();
            newCuerpo.calcularVelocidad(delta);
            newCuerpo.calcularPosicion(delta);

            context.setCuerpo(idx, newCuerpo);
        }
    }

    private boolean comprobarPausa() {
        if (context.isPaused()) {
            Object lock = context.getPauseLock();
            synchronized (lock) {
                while (context.isPaused() && !context.isStopped()) {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        if (context.isStopped()) {
                            return false;
                        }
                        Thread.currentThread().interrupt();
                        return false;
                    }
                }
            }
        }
        return !context.isStopped();
    }

    private boolean esperarBarrera(CyclicBarrier barrera) {
        try {
            barrera.await();
            return !context.isStopped();
        } catch (InterruptedException | BrokenBarrierException e) {
            if (context.isStopped()) {
                return false;
            }
            throw new RuntimeException(e);
        }
    }
}

package dev.lordvi.simulador.estrategias.metododirecto.bloques;

import dev.lordvi.simulador.entidades.AlgoritmoSimulador;
import dev.lordvi.simulador.entidades.Cronometro;
import dev.lordvi.simulador.entidades.Cuerpo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;

public class MDxBloques extends AlgoritmoSimulador {

    public MDxBloques(Cuerpo[] cuerpos, int maxP, int duracion, int delta) {
        super(cuerpos, maxP, duracion, delta);
    }

    @Override
    public void start() {
        int n = cuerposIniciales.length;
        double[][] fuerzasX = new double[n][n];
        double[][] fuerzasY = new double[n][n];

        List<Integer> secuencia = generarSecuenciaProcesos();

        for (int pAct : secuencia) {
            if (isStopped()) {
                break;
            }

            // Restaurar estado inicial para que cada corrida compare exactamente el mismo problema
            reiniciarCuerpos();
            notificarPasoForzado();

            CyclicBarrier barreraFuerzas = new CyclicBarrier(pAct);
            CyclicBarrier barreraCuerpos = new CyclicBarrier(pAct, () -> {
                if (!isStopped()) {
                    notificarPaso();
                }
            });

            List<MDBloqueWorker> workers = new ArrayList<>(pAct);

            // Reparto equitativo en bloques según pAct (y no maxP)
            int base = n / pAct;
            int resto = n % pAct;
            int idxIni = 0;
            for (int p = 0; p < pAct; p++) {
                int tam = base + (p < resto ? 1 : 0);
                int idxFin = idxIni + tam - 1;
                workers.add(new MDBloqueWorker(
                        this, idxIni, idxFin, duracion, delta,
                        barreraFuerzas, barreraCuerpos, fuerzasX, fuerzasY
                ));
                idxIni = idxFin + 1;
            }

            this.activeWorkers = workers;

            Cronometro crono = new Cronometro(pAct);
            crono.start();

            for (MDBloqueWorker t : workers) {
                t.start();
            }

            for (MDBloqueWorker dw : workers) {
                try {
                    dw.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            crono.stop();
            this.activeWorkers = null;

            if (!isStopped()) {
                notificarFinCorrida();
                addCronometro(crono);
            }
        }
    }
}

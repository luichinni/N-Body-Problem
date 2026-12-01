package dev.lordvi.simulador.estrategias.metododirecto.franjas;

import dev.lordvi.simulador.entidades.AlgoritmoSimulador;
import dev.lordvi.simulador.entidades.Cronometro;
import dev.lordvi.simulador.entidades.Cuerpo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;

public class MDxFranjas extends AlgoritmoSimulador {

    public MDxFranjas(Cuerpo[] cuerpos, int maxP, int duracion, int delta) {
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

            List<MDFranjaWorker> workers = new ArrayList<>(pAct);

            for (int p = 0; p < pAct; p++) {
                workers.add(new MDFranjaWorker(
                        this, p, pAct, duracion, delta,
                        barreraFuerzas, barreraCuerpos, fuerzasX, fuerzasY
                ));
            }

            this.activeWorkers = workers;

            Cronometro crono = new Cronometro(pAct);
            crono.start();

            for (MDFranjaWorker t : workers) {
                t.start();
            }

            for (MDFranjaWorker dw : workers) {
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

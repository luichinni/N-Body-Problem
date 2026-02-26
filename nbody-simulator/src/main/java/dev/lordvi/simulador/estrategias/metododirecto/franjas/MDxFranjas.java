package dev.lordvi.simulador.estrategias.metododirecto.franjas;

import dev.lordvi.simulador.entidades.Cronometro;
import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.entidades.AlgoritmoSimulador;
import dev.lordvi.simulador.estrategias.metododirecto.bloques.MDBloqueWorker;

import java.util.ArrayList;
import java.util.List;

public class MDxFranjas extends AlgoritmoSimulador {

    public MDxFranjas(Cuerpo[] cuerpos, int maxP, int duracion, int delta) {
        super(cuerpos, maxP, duracion, delta);
    }

    @Override
    public void start() {
        int pAct = 1;
        Cronometro crono;

        MDFranjaWorker.setMatrixSize(cuerpos.length);

        do {
            MDFranjaWorker.setWaitBarrier(pAct);
            // inicio medicion tiempo
            crono = new Cronometro(pAct);
            crono.start();

            List<MDFranjaWorker> workers = new ArrayList<>();

            // reparto los cuerpos y creo los threads
            for (int p = 0; p<pAct; p++){
                workers.add(new MDFranjaWorker(this, p, pAct, duracion, delta));
            }

            // inicio los threads
            for (MDFranjaWorker t : workers) {
                t.start();
            }

            // espero a que todos terminen
            for (MDFranjaWorker dw : workers) {
                try {
                    dw.join();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }

            // fin medicion tiempo
            crono.stop();
            if (!isStopped()) // para que no afecte los graficos
                addCronometro(crono);

            if (pAct == 1){
                pAct--;
            }

            pAct+=PStep();
        }while(pAct<= maxP && !isStopped());
    }
}

package dev.lordvi.simulador.estrategias.metododirecto.bloques;

import dev.lordvi.simulador.entidades.Cronometro;
import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.entidades.AlgoritmoSimulador;

import java.util.ArrayList;
import java.util.List;

public class MDxBloques extends AlgoritmoSimulador {

    public MDxBloques(Cuerpo[] cuerpos, int maxP, int duracion, int delta) {
        super(cuerpos, maxP, duracion, delta);
    }

    @Override
    public void start() {
        int pAct = 1;
        Cronometro crono;

        MDBloqueWorker.setMatrixSize(cuerpos.length);

        do {
            MDBloqueWorker.setWaitBarrier(pAct);
            // inicio medicion tiempo
            crono = new Cronometro(pAct);
            crono.start();

            List<MDBloqueWorker> workers = new ArrayList<>();

            // reparto los cuerpos y creo los threads
            int np = cuerpos.length / maxP; // cuerpos por proceso
            for (int p = 0; p<pAct; p++){
                int idxIni = p * np;
                int idxFin = ((p+1)==pAct) ? cuerpos.length-1 : (p * np) + np - 1;
                workers.add(new MDBloqueWorker(this, idxIni, idxFin, duracion, delta));
            }

            // inicio los threads
            for (MDBloqueWorker t : workers) {
                t.start();
            }

            // espero a que todos terminen
            for (Thread dw : workers) {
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

package dev.lordvi.viejoborrar;

import dev.lordvi.simulador.entidades.Cronometro;
import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.interfaces.IAlgoritmoSimulador;
import dev.lordvi.simulador.interfaces.IObserver;

import java.util.ArrayList;
import java.util.List;

public class MetodoDirecto implements IAlgoritmoSimulador{

    private Signal<Cuerpo[]> observer;

    @Override
    public List<Cronometro> Ejecutar(Cuerpo[] cuerpos, int maxProcesos, int duracion, int tamPasos) throws Exception {
        System.out.println(cuerpos.length);
        System.out.println(maxProcesos);
        if (maxProcesos > cuerpos.length)
            throw new Exception("No puede haber procesos que cuerpos");

        // creo maxP espacios pero los minP-1 espacios no se utilizan
        List<Cronometro> resultados = new ArrayList<>();

        for (int P = 1; P <= maxProcesos; P++/*P *= 2*/) { // en potencias de dos se procesa menos. ToDo: revisar

            MetodoDirectoWorker.setup(P, cuerpos);

            double cantNRound = Math.round(((double)cuerpos.length / (double)P));
            int cantN = (int) cantNRound;

            // Inicio de medicion de tiempo
            long start = System.nanoTime();

            ArrayList<MetodoDirectoWorker> workers = new ArrayList<>();

            // Disparo los procesos
            for (int nP = 0; nP < P; nP++) {
                try {
                    int idxIni = nP * cantN;
                    int idxFin = idxIni + cantN - 1;
                    if (idxFin >= cuerpos.length || nP == P-1 ) idxFin = cuerpos.length - 1;

                    MetodoDirectoWorker mdw;
                    mdw = new MetodoDirectoWorker(idxIni, idxFin, duracion, tamPasos);
                    mdw.start(); // start crea un nuevo thread independiente

                    workers.add(mdw);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

            // Espero a que todos terminen
            for (MetodoDirectoWorker dw : workers) {
                try {
                    dw.join();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }

            // Fin de medicion
            long end = System.nanoTime();
            resultados.add(new Cronometro(P, (long) ((end-start)*1e-6))); // guardo en ms
        }

        return resultados;
    }

    @Override
    public void subscribe(IObserver<Cuerpo[]> obs) {
            MetodoDirectoWorker.subscribe(obs);
    }

    @Override
    public String toString() {
        return "Método Directo";
    }
}

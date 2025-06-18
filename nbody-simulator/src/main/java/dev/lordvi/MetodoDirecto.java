package dev.lordvi;

import java.util.ArrayList;
import java.util.Dictionary;
import java.util.List;

public class MetodoDirecto {
    private int duracion;
    private int tamPaso;
    private int minP;
    private int maxP;

    public MetodoDirecto(int duracion, int tamPaso, int minP, int maxP) {
        this.duracion = duracion;
        this.tamPaso = tamPaso;
        this.minP = minP;
        this.maxP = maxP;
    }

    public void setDuracion(int duracion) { this.duracion = duracion; }
    public void setTamPaso(int tamPaso) { this.tamPaso = tamPaso; }
    public void setMinP(int minP) { this.minP = minP; }
    public void setMaxP(int maxP) { this.maxP = maxP; }

    public List<double[]> Ejecutar(Cuerpo[] cuerpos) {
        // creo maxP espacios pero los minP-1 espacios no se utilizan
        List<double[]> resultados = new ArrayList<>();

        for (int P = this.minP; P <= this.maxP; P *= 2) {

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
                    mdw = new MetodoDirectoWorker(idxIni, idxFin, this.duracion, this.tamPaso);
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
            resultados.add(new double[]{ P, (end-start)*1e-6}); // guardo en ms
        }

        return resultados;
    }
}

package dev.lordvi.estrategias;

import dev.lordvi.entidades.Cuerpo;
import dev.lordvi.estructuras.QuadTree;
import dev.lordvi.estructuras.SpaceQuadTree;
import dev.lordvi.simulador.IEstrategiaSimulador;

import javax.swing.text.html.parser.Parser;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MetodoBarnesHut implements IEstrategiaSimulador {
    @Override
    public List<double[]> Ejecutar(Cuerpo[] cuerpos, int minProcesos, int maxProcesos, int duracion, int tamPasos) throws Exception {
        // SEGURO ES RE COSTOSO EL CALCULO
        double maxX = Arrays.stream(cuerpos).max((cuerpo, t1) -> Double.compare(cuerpo.getPosicion().x, t1.getPosicion().x)).get().getPosicion().x;
        double maxY = Arrays.stream(cuerpos).max((cuerpo, t1) -> Double.compare(cuerpo.getPosicion().y, t1.getPosicion().y)).get().getPosicion().y;

        //SpaceQuadTree qt = new SpaceQuadTree(0,0,Math.max(maxX, maxY)*1.5);
        QuadTree qt = new QuadTree((int)Math.round(Math.max(maxX, maxY)*1.5));

        List<double[]> resultados = new ArrayList<>();

        for (int P = minProcesos; P <= maxProcesos; P *= 2) { // en potencias de dos se procesa menos. ToDo: revisar

            MetodoBarnesHutWorker.setup(P, cuerpos);

            double critApertura = 0.5; // ToDo: hacerlo configurable

            // Inicio de medicion de tiempo
            long start = System.nanoTime();

            ArrayList<MetodoBarnesHutWorker> workers = new ArrayList<>();

            // Disparo los procesos
            for (int nP = 0; nP < P; nP++) {
                try {
                    MetodoBarnesHutWorker mbhw;
                    mbhw = new MetodoBarnesHutWorker(qt, critApertura, duracion, tamPasos);
                    mbhw.start(); // start crea un nuevo thread independiente

                    workers.add(mbhw);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

            // Espero a que todos terminen
            for (MetodoBarnesHutWorker bhw : workers) {
                try {
                    bhw.join();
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

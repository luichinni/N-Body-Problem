package dev.lordvi;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class Main {
    public static void main(String[] args) {
        // Cantidad de pasos = duracion / tamPasos
        int duracion = 100; // En segundos
        int tamPaso = 10; // En segundos
        int minP = 1;
        int maxP = 5000;

        // sistema solar
        Cuerpo[] cuerpos = {
                new Cuerpo(0, 0, 1.989e30, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(57.909e6 * 10e3 /*metros*/, 0, 3.302e23, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(108.208e6 * 10e3 /*metros*/, 0, 4.8690e24, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(149.597e6 * 10e3 /*metros*/, 0, 5.9742e24, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(227.936e6 * 10e3 /*metros*/, 0, 6.4191e23, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(778.412e6 * 10e3 /*metros*/, 0, 1.8987e27, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(1.426e9 * 10e3 /*metros*/, 0, 5.6851e26, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(2.870e9 * 10e3 /*metros*/, 0, 8.6849e25, new Vector2(1, 1), new Vector2(1, 1)),
                new Cuerpo(4.498e9 * 10e3 /*metros*/, 0, 1.0244e26, new Vector2(1, 1), new Vector2(1, 1)),
        };
        ArrayList<Cuerpo> cuerps = new ArrayList<>();
        for (int i = 0; i < 5000; i++) {
            cuerps.add(new Cuerpo(Math.random()*1000, Math.random()*1000, Math.random()*1000, new Vector2(Math.random()*10, Math.random()*10), new Vector2(Math.random()*10, Math.random()*10)));
        }
        cuerpos = cuerps.toArray(new Cuerpo[cuerps.size()]);

        MetodoDirecto md = new MetodoDirecto(duracion, tamPaso, minP, maxP);
        List<double[]> rta = md.Ejecutar(cuerpos);
        System.out.println("P\t|\tTiempo (ms)");
        for (double[] res : rta) {
            System.out.println((int)res[0] + "\t|\t" + res[1]);
        }
    }
}
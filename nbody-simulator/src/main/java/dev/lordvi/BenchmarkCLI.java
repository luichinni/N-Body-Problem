package dev.lordvi;

import dev.lordvi.simulador.entidades.AlgoritmoSimulador;
import dev.lordvi.simulador.entidades.Cronometro;
import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.entidades.SnapshotMonitor;
import dev.lordvi.simulador.entidades.Vector2;
import dev.lordvi.simulador.estrategias.metododirecto.bloques.MDxBloques;
import dev.lordvi.simulador.estrategias.metododirecto.franjas.MDxFranjas;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Ejecutor por línea de comandos (headless, sin dependencias de Swing) pensado
 * para benchmarks reproducibles y para ejecutar el motor Java directamente desde Google Colab.
 *
 * Ejemplos de uso:
 *   java -cp out dev.lordvi.BenchmarkCLI --mode benchmark --algo both --bodies 1000 --steps 100 --dt 10 --threads 1,2,4,8 --out metricas.csv
 *   java -cp out dev.lordvi.BenchmarkCLI --mode trajectory --algo franjas --bodies 120 --steps 200 --dt 10 --threads 4 --out trayectorias.csv
 */
public class BenchmarkCLI {

    public static void main(String[] args) throws IOException {
        Locale.setDefault(Locale.US);

        String mode = "benchmark";
        String algo = "both";
        int bodies = 500;
        int steps = 100;
        int dt = 10;
        long seed = 42L;
        String threadsArg = null;
        String outFile = "output.csv";

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--mode" -> mode = args[++i];
                case "--algo" -> algo = args[++i];
                case "--bodies" -> bodies = Integer.parseInt(args[++i]);
                case "--steps" -> steps = Integer.parseInt(args[++i]);
                case "--dt" -> dt = Integer.parseInt(args[++i]);
                case "--seed" -> seed = Long.parseLong(args[++i]);
                case "--threads" -> threadsArg = args[++i];
                case "--out" -> outFile = args[++i];
                default -> System.err.println("Argumento ignorado: " + args[i]);
            }
        }

        int duracion = steps * dt;
        Cuerpo[] galaxia = generarGalaxiaKepleriana(bodies, seed);

        if ("trajectory".equalsIgnoreCase(mode)) {
            int p = (threadsArg != null) ? Integer.parseInt(threadsArg.split(",")[0].trim()) : Math.min(4, bodies);
            ejecutarTrayectoria(galaxia, algo, p, duracion, dt, outFile);
        } else {
            List<Integer> secuencia = parsearHilos(threadsArg, bodies);
            ejecutarBenchmark(galaxia, algo, secuencia, duracion, dt, steps, outFile);
        }
    }

    public static Cuerpo[] generarGalaxiaKepleriana(int cantidad, long seed) {
        Random r = new Random(seed);
        Cuerpo[] arr = new Cuerpo[cantidad];

        double masaCentral = 5.0e11;
        double radioMin = 30.0;
        double radioMax = 220.0;

        Cuerpo centro = new Cuerpo(0.0, 0.0, masaCentral, new Vector2(0, 0), new Vector2(0, 0));
        centro.setId(0);
        arr[0] = centro;

        for (int i = 1; i < cantidad; i++) {
            double angulo = r.nextDouble() * 2.0 * Math.PI;
            double radio = radioMin + (radioMax - radioMin) * Math.sqrt(r.nextDouble());
            double x = radio * Math.cos(angulo);
            double y = radio * Math.sin(angulo);
            double masa = 1.0e6 + r.nextDouble() * 9.0e7;

            double vOrb = Math.sqrt(Cuerpo.G * masaCentral / radio);
            double vx = -vOrb * Math.sin(angulo);
            double vy = vOrb * Math.cos(angulo);

            Cuerpo c = new Cuerpo(x, y, masa, new Vector2(vx, vy), new Vector2(0, 0));
            c.setId(i);
            arr[i] = c;
        }
        return arr;
    }

    private static List<Integer> parsearHilos(String threadsArg, int maxBodies) {
        List<Integer> lista = new ArrayList<>();
        if (threadsArg == null || threadsArg.isBlank()) {
            int cores = Runtime.getRuntime().availableProcessors();
            int[] defaults = {1, 2, 4, 8, cores, cores * 2};
            for (int v : defaults) {
                if (v >= 1 && v <= maxBodies && !lista.contains(v)) {
                    lista.add(v);
                }
            }
            lista.sort(Integer::compareTo);
            return lista;
        }
        for (String part : threadsArg.split(",")) {
            int v = Integer.parseInt(part.trim());
            if (v >= 1 && v <= maxBodies && !lista.contains(v)) {
                lista.add(v);
            }
        }
        if (!lista.contains(1)) {
            lista.add(0, 1);
        }
        return lista;
    }

    private static void ejecutarBenchmark(
            Cuerpo[] galaxia,
            String algo,
            List<Integer> secuencia,
            int duracion,
            int dt,
            int steps,
            String outFile) throws IOException {

        int maxP = secuencia.stream().mapToInt(Integer::intValue).max().orElse(1);
        List<String> algoritmos = new ArrayList<>();
        if ("both".equalsIgnoreCase(algo)) {
            algoritmos.add("bloques");
            algoritmos.add("franjas");
        } else {
            algoritmos.add(algo.toLowerCase());
        }

        // Warmup corto del JIT para mediciones más estables
        AlgoritmoSimulador warmup = new MDxFranjas(galaxia, Math.min(2, galaxia.length), dt * 3, dt);
        warmup.setNotificarUI(false);
        warmup.setSecuenciaProcesos(List.of(Math.min(2, galaxia.length)));
        warmup.start();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outFile))) {
            bw.write("algoritmo,n_cuerpos,pasos,threads,tiempo_ms,speedup,eficiencia");
            bw.newLine();

            for (String nombre : algoritmos) {
                AlgoritmoSimulador sim = "bloques".equals(nombre)
                        ? new MDxBloques(galaxia, maxP, duracion, dt)
                        : new MDxFranjas(galaxia, maxP, duracion, dt);

                sim.setNotificarUI(false);
                sim.setSecuenciaProcesos(secuencia);
                sim.start();

                List<Cronometro> resultados = sim.getCronometros();
                double tSeq = resultados.isEmpty() ? 1.0 : Math.max(resultados.get(0).getTimeMS(), 1e-6);

                for (Cronometro c : resultados) {
                    int p = c.getCantProcesos();
                    double tMs = c.getTimeMS();
                    double sp = tSeq / Math.max(tMs, 1e-6);
                    double ef = sp / p;
                    bw.write(String.format("%s,%d,%d,%d,%.4f,%.6f,%.6f",
                            nombre, galaxia.length, steps, p, tMs, sp, ef));
                    bw.newLine();
                }
            }
        }

        System.out.println("Benchmark exportado en: " + outFile);
    }

    private static void ejecutarTrayectoria(
            Cuerpo[] galaxia,
            String algo,
            int threads,
            int duracion,
            int dt,
            String outFile) throws IOException {

        SnapshotMonitor<List<Cuerpo>> monitor = new SnapshotMonitor<>();
        AtomicInteger pasoCounter = new AtomicInteger(0);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outFile))) {
            bw.write("paso,tiempo,id,masa,x,y,vx,vy");
            bw.newLine();

            monitor.subscribe(snap -> {
                int paso = pasoCounter.getAndIncrement();
                int tiempo = paso * dt;
                try {
                    for (Cuerpo c : snap) {
                        bw.write(String.format("%d,%d,%d,%.6e,%.6f,%.6f,%.6f,%.6f",
                                paso, tiempo, c.getId(), c.getMasa(),
                                c.getPosicion().x, c.getPosicion().y,
                                c.getVelocidad().x, c.getVelocidad().y));
                        bw.newLine();
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });

            AlgoritmoSimulador sim = "bloques".equalsIgnoreCase(algo)
                    ? new MDxBloques(galaxia, threads, duracion, dt)
                    : new MDxFranjas(galaxia, threads, duracion, dt);

            sim.setSnapshotMonitor(monitor);
            sim.setNotificarUI(true);
            sim.setThrottleNotificaciones(false);
            sim.setSecuenciaProcesos(List.of(threads));
            sim.start();
        }

        System.out.println("Trayectorias exportadas en: " + outFile);
    }
}

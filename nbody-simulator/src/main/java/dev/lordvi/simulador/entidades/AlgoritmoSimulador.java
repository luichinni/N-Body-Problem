package dev.lordvi.simulador.entidades;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

public abstract class AlgoritmoSimulador {
    protected final Cuerpo[] cuerposIniciales;
    protected Cuerpo[] cuerpos;
    protected int maxP, duracion, delta;

    protected List<Cronometro> cronometros;

    protected SnapshotMonitor<List<Cuerpo>> snapMonitor;
    protected SnapshotMonitor<List<Cronometro>> cronoMonitor;

    protected volatile boolean stopped = false;
    protected volatile boolean paused = false;

    protected final Object pauseLock = new Object();
    protected volatile List<? extends Thread> activeWorkers;

    protected boolean notificarUI = true;
    protected boolean throttleNotificaciones = true;
    private long ultimaNotificacionNs = 0;
    private static final long INTERVALO_MIN_UI_NS = 16_000_000L; // ~60 FPS

    private List<Integer> secuenciaProcesosCustom = null;

    public AlgoritmoSimulador(Cuerpo[] cuerpos, int maxP, int duracion, int delta) {
        if (cuerpos == null || cuerpos.length == 0)
            throw new RuntimeException("Debe haber al menos un cuerpo para simular");
        if (maxP <= 0)
            throw new RuntimeException("La cantidad de procesos debe ser mayor a 0");
        if (maxP > cuerpos.length)
            throw new RuntimeException("No puede haber más procesos que cuerpos");
        if (delta <= 0)
            throw new RuntimeException("El tamaño de paso (delta) debe ser mayor a 0");

        this.cuerposIniciales = clonarArreglo(cuerpos);
        this.cuerpos = clonarArreglo(cuerpos);
        this.maxP = maxP;
        this.duracion = duracion;
        this.delta = delta;

        this.cronometros = new ArrayList<>();
    }

    private static Cuerpo[] clonarArreglo(Cuerpo[] origen) {
        Cuerpo[] copia = new Cuerpo[origen.length];
        for (int i = 0; i < origen.length; i++) {
            copia[i] = origen[i].clonar();
            if (copia[i].getId() < 0) {
                copia[i].setId(i);
            }
        }
        return copia;
    }

    protected void reiniciarCuerpos() {
        this.cuerpos = clonarArreglo(this.cuerposIniciales);
        this.ultimaNotificacionNs = 0;
    }

    // En este metodo se disparan los workers que necesitan conocer a AlgoritmoSimulador (this) como contexto
    // para obtener los cuerpos y el estado de simulacion (pausa, detencion, reanudacion) y a su vez poder
    // publicar snapshots de los cuerpos
    public abstract void start();

    public int PStep() {
        if (maxP < 10) return 1;
        int step = (int) Math.pow(10, (int) Math.log10(maxP / 10.0));
        return Math.max(1, step);
    }

    /**
     * Genera la secuencia de cantidades de hilos a evaluar, evitando bucles infinitos
     * e incluyendo siempre el rango de núcleos físicos disponibles.
     */
    public List<Integer> generarSecuenciaProcesos() {
        if (secuenciaProcesosCustom != null && !secuenciaProcesosCustom.isEmpty()) {
            return new ArrayList<>(secuenciaProcesosCustom);
        }

        TreeSet<Integer> valores = new TreeSet<>();
        valores.add(1);

        if (maxP <= 16) {
            for (int p = 2; p <= maxP; p++) {
                valores.add(p);
            }
        } else {
            int cores = Runtime.getRuntime().availableProcessors();
            for (int p = 2; p <= Math.min(maxP, cores); p *= 2) {
                valores.add(p);
            }
            if (cores <= maxP) {
                valores.add(cores);
            }
            int step = PStep();
            for (int p = step; p <= maxP; p += step) {
                if (p > 0) {
                    valores.add(p);
                }
            }
            valores.add(maxP);
        }

        return new ArrayList<>(valores);
    }

    public void setSecuenciaProcesos(List<Integer> secuencia) {
        this.secuenciaProcesosCustom = secuencia;
    }

    public void setNotificarUI(boolean notificarUI) {
        this.notificarUI = notificarUI;
    }

    public boolean isNotificarUI() {
        return notificarUI;
    }

    public void setThrottleNotificaciones(boolean throttle) {
        this.throttleNotificaciones = throttle;
    }

    public void stop() {
        synchronized (pauseLock) {
            paused = false;
            stopped = true;
            pauseLock.notifyAll();
        }
        List<? extends Thread> workers = activeWorkers;
        if (workers != null) {
            for (Thread w : workers) {
                w.interrupt();
            }
        }
    }

    public void pause() {
        synchronized (pauseLock) {
            paused = true;
        }
    }

    public void resume() {
        synchronized (pauseLock) {
            if (!stopped) {
                paused = false;
                pauseLock.notifyAll();
            }
        }
    }

    public Object getPauseLock() {
        return pauseLock;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isStopped() {
        return stopped;
    }

    public Cuerpo[] getCuerpos() {
        return cuerpos;
    }

    public void setCuerpos(Cuerpo[] cuerpos) {
        this.cuerpos = cuerpos;
    }

    public void setCuerpo(int idx, Cuerpo c) {
        this.cuerpos[idx] = c;
    }

    public void notificarPaso() {
        if (!notificarUI || snapMonitor == null) {
            return;
        }
        if (throttleNotificaciones) {
            long ahora = System.nanoTime();
            if (ahora - ultimaNotificacionNs < INTERVALO_MIN_UI_NS) {
                return;
            }
            ultimaNotificacionNs = ahora;
        }
        // Se ejecuta desde el barrierAction (todos los workers están detenidos en la barrera):
        // copiar el arreglo aquí es 100% seguro y libre de race conditions.
        snapMonitor.push(Arrays.asList(cuerpos.clone()));
    }

    public void notificarPasoForzado() {
        if (!notificarUI || snapMonitor == null) {
            return;
        }
        snapMonitor.push(Arrays.asList(cuerpos.clone()));
    }

    public void notificarFinCorrida() {
        if (throttleNotificaciones) {
            notificarPasoForzado();
        }
    }

    public void setSnapshotMonitor(SnapshotMonitor<List<Cuerpo>> snapMonitor) {
        this.snapMonitor = snapMonitor;
    }

    public SnapshotMonitor<List<Cuerpo>> getSnapshotMonitor() {
        return snapMonitor;
    }

    public void setCronoMonitor(SnapshotMonitor<List<Cronometro>> cronoMonitor) {
        this.cronoMonitor = cronoMonitor;
    }

    public SnapshotMonitor<List<Cronometro>> getCronoMonitor() {
        return cronoMonitor;
    }

    protected void addCronometro(Cronometro c) {
        System.out.printf("Registrando: %d threads en %.2f ms%n", c.getCantProcesos(), c.getTimeMS());
        cronometros.add(c);
        if (cronoMonitor != null) {
            cronoMonitor.push(new ArrayList<>(cronometros));
        }
    }

    public List<Cronometro> getCronometros() {
        return new ArrayList<>(cronometros);
    }
}

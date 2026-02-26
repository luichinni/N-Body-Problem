package dev.lordvi.simulador.entidades;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReferenceArray;

public abstract class AlgoritmoSimulador {
    protected Cuerpo[] cuerpos;
    protected int maxP, duracion, delta;

    protected List<Cronometro> cronometros;

    protected SnapshotMonitor<List<Cuerpo>> snapMonitor;
    protected SnapshotMonitor<List<Cronometro>> cronoMonitor;

    protected boolean stopped = false;
    protected boolean paused = false;

    protected Object pauseLock = new Object();

    public AlgoritmoSimulador(Cuerpo[] cuerpos, int maxP, int duracion, int delta) {
        if (maxP > cuerpos.length)
            throw new RuntimeException("No puede haber más procesos que cuerpos");

        this.cuerpos = cuerpos;
        this.maxP = maxP;
        this.duracion = duracion;
        this.delta = delta;

        this.cronometros = new ArrayList<>();
    }

    // En este metodo se disparan los workers que necesitan conocer a AlgoritmoSimulador (this) como contexto
    // para obtener los cuerpos y el estado de simulacion (pausa, detencion, reanudacion) y a su vez poder
    // publicar snapshots de los cuerpos
    public abstract void start();

    public int PStep() {
        int step = (int) Math.pow(10, (int) Math.log10(maxP / 10.0));
        return Math.max(1, step);  // asegura al menos 1
    }

    public void stop() {
        synchronized (pauseLock) {
            paused = false;
            stopped = true;
            pauseLock.notifyAll();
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
    public synchronized boolean isPaused() {
        return paused;
    }
    public synchronized boolean isStopped() {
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
        snapMonitor.push(Arrays.stream(cuerpos).toList());
    }
    public void setSnapshotMonitor(SnapshotMonitor<List<Cuerpo>> snapMonitor) {
        this.snapMonitor = snapMonitor;
    }
    public SnapshotMonitor<List<Cuerpo>> getSnapshotMonitor() {
        return snapMonitor; // snapMonitor es un monitor que guarda la ultima snapshot de los cuerpos y notifica a los observadores que se suscribieron
    }

    public void setCronoMonitor(SnapshotMonitor<List<Cronometro>> cronoMonitor) {
        this.cronoMonitor = cronoMonitor;
    }
    public SnapshotMonitor<List<Cronometro>> getCronoMonitor() {
        return cronoMonitor;
    }
    protected void addCronometro(Cronometro c) {
        System.out.println("Registrando: " + c.getCantProcesos() + " en  " + c.getTimeMS() + " ms");
        cronometros.add(c);
        cronoMonitor.push(cronometros);
    }
}

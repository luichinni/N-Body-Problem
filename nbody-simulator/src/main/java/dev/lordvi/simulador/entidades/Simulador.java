package dev.lordvi.simulador.entidades;

import dev.lordvi.simulador.entidades.AlgoritmoSimulador;
import dev.lordvi.simulador.entidades.Cronometro;
import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.entidades.SnapshotMonitor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class Simulador {

    private List<Cuerpo> cuerpos = new ArrayList<>();

    private SnapshotMonitor<List<Cuerpo>> snapshotMonitor;

    private SnapshotMonitor<List<Cronometro>> cronometroMonitor;

    public Simulador(
            SnapshotMonitor<List<Cuerpo>> snapshotMonitor,
            SnapshotMonitor<List<Cronometro>> cronometroMonitor)
    {
        this.snapshotMonitor = snapshotMonitor;
        this.cronometroMonitor = cronometroMonitor;
    }

    public void setCuerpos(List<Cuerpo> cuerpos) {
        this.cuerpos = cuerpos;
    }

    public void addCuerpo(Cuerpo c) {
        this.cuerpos.add(c);
    }

    public void removeCuerpo(Cuerpo c) {
        this.cuerpos.remove(c);
    }

    public List<Cuerpo> getCuerpos() {
        return cuerpos;
    }

    public void ejecutar(
            int maxProcesos,
            int tiempoTotal,
            int paso,
            AlgoritmoFactory factory)
    {
        AlgoritmoSimulador algoritmo = factory.crear(cuerpos.toArray(Cuerpo[]::new), maxProcesos, tiempoTotal, paso);
        algoritmo.setSnapshotMonitor(snapshotMonitor);
        algoritmo.setCronoMonitor(cronometroMonitor);

        algoritmo.start();
    }

    @FunctionalInterface
    public interface AlgoritmoFactory {

        AlgoritmoSimulador crear(
                Cuerpo[] cuerpos,
                int procesos,
                int duracion,
                int delta
        );
    }

}
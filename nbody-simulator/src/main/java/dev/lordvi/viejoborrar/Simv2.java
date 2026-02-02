package dev.lordvi.viejoborrar;

import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.interfaces.IAlgoritmoSimulador;

import java.util.ArrayList;
import java.util.List;

public class Simv2 {
    // Config
    private IAlgoritmoSimulador algoritmo;
    private double duracion; // en segundos
    private double deltaPaso; // en segundos
    private int maxProcesos;

    public void setAlgoritmo(IAlgoritmoSimulador algoritmo){
        this.algoritmo = algoritmo;
    }
    public void setDuracion(double duracion) {
        this.duracion = duracion;
    }
    public void setDeltaPaso(double delta) {
        this.deltaPaso = delta;
    }
    public void setMaxProcesos(int maxProcesos) {
        this.maxProcesos = maxProcesos;
    }

    // Cuerpos
    private int nextId = 0;
    private List<Cuerpo> cuerpos = null;

    public void agregarCuerpo(Cuerpo c) {
        if (cuerpos == null) cuerpos = new ArrayList<>();
        c.setId(nextId);
        cuerpos.add(c);
        nextId++;
    }
    public void eliminarCuerpoPorId(int id) {
        if (cuerpos == null) return;
        cuerpos.removeIf(c -> c.getId() == id);
    }
    public List<Cuerpo> getCuerpos() {
        return cuerpos;
    }

    // señales / eventos

}

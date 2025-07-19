package dev.lordvi.simulador;

import dev.lordvi.entidades.Cuerpo;

import java.util.List;

public interface IEstrategiaSimulador {
    public List<double[]> Ejecutar(Cuerpo[] cuerpos, int minProcesos, int maxProcesos, int duracion, int tamPasos) throws Exception;
}

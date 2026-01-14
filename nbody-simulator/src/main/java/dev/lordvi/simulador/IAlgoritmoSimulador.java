package dev.lordvi.simulador;

import dev.lordvi.entidades.Cronometro;
import dev.lordvi.entidades.Cuerpo;

import java.util.List;

public interface IAlgoritmoSimulador {
    public List<Cronometro> Ejecutar(
            Cuerpo[] cuerpos,
            int maxProcesos,
            int duracion,
            int tamPasos
    ) throws Exception;

    public Cuerpo[] getSnapshot();
}

package dev.lordvi.simulador;

import dev.lordvi.entidades.Cuerpo;
import dev.lordvi.entidades.Vector2;

import java.util.ArrayList;
import java.util.List;

public class Simulador {
    private static Simulador s_simInstance = null;

    private Simulador() {
        // hago singleton para ahorrarme el pasamano de instancias
    }

    public static Simulador getInstance(){
        if (s_simInstance == null){
            s_simInstance = new Simulador();
        }
        return s_simInstance;
    }

    private Cuerpo[] _cuerpos;
    private IEstrategiaSimulador _estrategia;
    private int _minProcesos=1, _maxProcesos=10;
    // Cantidad de pasos = duracion / tamPasos
    private int _tamPasos=10, _duracion=100; // en segundos ambas

    public List<double[]> Ejecutar(){
        try {
            return _estrategia.Ejecutar(
                    _cuerpos,
                    _minProcesos,
                    _maxProcesos,
                    _duracion,
                    _tamPasos
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Cuerpo[] generateRandomBodies(int N){
        ArrayList<Cuerpo> randBodies = new ArrayList<>();
        for (int i = 0; i < N; i++) {
            randBodies.add(
                    new Cuerpo(
                            Math.random()*10e6,
                            Math.random()*10e6,
                            Math.random()*10e10,
                            new Vector2(
                                    Math.random()*10e2,
                                    Math.random()*10e2
                            ),
                            new Vector2(
                                    Math.random()*10e2,
                                    Math.random()*10e2
                            )
                    )
            );
        }

        setBodies(randBodies.toArray(new Cuerpo[randBodies.size()]));

        return _cuerpos;
    }

    public void setDuracion(int duracion){
        _duracion = duracion;
    }

    public void setTamPasos(int tamPasos){
        _tamPasos = tamPasos;
    }

    public void setCantMinProcesos(int minP){
        _minProcesos = minP;
    }

    public void setCantMaxProcesos(int maxP){
        _maxProcesos = maxP;
    }

    public void setBodies(Cuerpo[] cuerpos){
        _cuerpos = cuerpos;
    }

    public void setStrategy(IEstrategiaSimulador estrategia){
        _estrategia = estrategia;
    }
}

package dev.lordvi.viejoborrar;

import dev.lordvi.simulador.entidades.Cronometro;
import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.entidades.Vector2;
import dev.lordvi.simulador.interfaces.IAlgoritmoSimulador;

import java.util.ArrayList;
import java.util.List;

public class Simulador {
    private static Simulador s_simInstance = null;

    private Simulador() {
        // hago singleton para ahorrarme el pasamano de instancias
        _cuerpos = new ArrayList<>();
    }

    public static Simulador getInstance(){
        if (s_simInstance == null){
            s_simInstance = new Simulador();
        }
        return s_simInstance;
    }

    private ArrayList<Cuerpo> _cuerpos;
    private IAlgoritmoSimulador _estrategia;
    private int _maxProcesos=10;
    // Cantidad de pasos = duracion / tamPasos
    private int _tamPasos=10, _duracion=100; // en segundos ambas

    public List<Cronometro> Ejecutar(){
        List<Cronometro> rta;
        try {
             rta = _estrategia.Ejecutar(
                    _cuerpos.toArray(new Cuerpo[_cuerpos.size()]),
                    _maxProcesos,
                    _duracion,
                    _tamPasos
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return rta;
    }

    public Cuerpo[] generateRandomBodies(int N){
        ArrayList<Cuerpo> randBodies = new ArrayList<>();
        for (int i = 0; i < N; i++) {
            Cuerpo nBody = new Cuerpo(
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
            );
            nBody.setId(i);
            randBodies.add(nBody);
        }

        //setBodies(randBodies);

        return randBodies.toArray(new Cuerpo[randBodies.size()]);
    }

    public int getCantCuerpos(){
        return _cuerpos.size();
    }

    public void setDuracion(int duracion){
        _duracion = duracion;
    }

    public void setTamPasos(int tamPasos){
        _tamPasos = tamPasos;
    }

    public void setCantMaxProcesos(int maxP){
        _maxProcesos = maxP;
    }

    public void addBody(Cuerpo c) {
        c.setId(_cuerpos.size());
        _cuerpos.add(c);
    }

    public void removeBody(int id) {
        _cuerpos.removeIf(c -> c.getId() == id);
    }

    public void setBodies(ArrayList<Cuerpo> cuerpos){
        _cuerpos = cuerpos;
    }

    public void setAlgoritmo(IAlgoritmoSimulador estrategia){
        _estrategia = estrategia;
    }


}

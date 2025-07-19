package dev.lordvi.estructuras;

import dev.lordvi.entidades.Cuerpo;
import dev.lordvi.entidades.Vector2;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class QuadTree {
    private Cuerpo dato;
    private int tamEspacio;
    private List<QuadTree> hijos = null;

    private Semaphore mutexNodo = new Semaphore(1);

    public QuadTree(int tamEspacio){ this(tamEspacio, null); }
    public QuadTree(int tamEspacio, Cuerpo cuerpo){
        this.tamEspacio = tamEspacio;
        this.dato = cuerpo;
    }
    public Cuerpo getDato(){
        return dato;
    }
    public void setDato(Cuerpo cuerpo){
        this.dato = cuerpo;
    }
    public void Obtener(){
        try {
            mutexNodo.acquire();
        }catch (Exception e){
            throw new RuntimeException();
        }
    }
    public void Liberar(){
        mutexNodo.release();
    }
    public boolean Insertar(Cuerpo nueCuerpo){
        Obtener();
        // Si no es hoja sigo bajando
        if (hijos != null){
            Liberar();
            return InsertarEnHijo(nueCuerpo);
        }

        // Si es hoja, ya tiene cuerpo y están en la misma posicion
        if (this.dato != null && nueCuerpo.mismaPosicion(this.dato)){
            Liberar();
            return false;
        }

        // Si es hoja y ya tiene cuerpo asignado
        if (this.dato != null){
            Dividir();
            Liberar();
            InsertarEnHijo(this.dato);
            return InsertarEnHijo(nueCuerpo);
        }

        // Si es hoja y no tiene cuerpo asignado
        this.dato = nueCuerpo;
        Liberar();
        return true;
    }
    public boolean InsertarEnHijo(Cuerpo nueCuerpo){
        int medio = this.tamEspacio / 2;
        int idx = ((nueCuerpo.getPosicion().x < medio) ? 0 : 1)
                + ((nueCuerpo.getPosicion().y < medio) ? 0 : 2);

        boolean pudo = this.hijos.get(idx).Insertar(nueCuerpo);

        RecalcularNodo();

        return pudo;
    }
    public void Dividir(){
        /*
        *  0 | 1
        * ---|----
        *  2 | 3
        * */
        int nueTam = this.tamEspacio / 2;
        this.hijos = new ArrayList<>(4);
        this.hijos.add(0, new QuadTree(nueTam));
        this.hijos.add(1, new QuadTree(nueTam));
        this.hijos.add(2, new QuadTree(nueTam));
        this.hijos.add(3, new QuadTree(nueTam));
    }
    public void RecalcularNodo(){
        Obtener();
        if (hijos==null) return;

        dato = new Cuerpo(0, 0, 0);

        Vector2 nuePos = new Vector2(0,0);
        Vector2 nueAcel = new Vector2(0, 0);
        Vector2 nueVel = new Vector2(0, 0);

        nuePos = nuePos.add(dato.getPosicion().mul(dato.getMasa()));
        nueAcel = nueAcel.add(dato.getAceleracion().mul(dato.getMasa()));
        nueVel = nueVel.add(dato.getVelocidad().mul(dato.getMasa()));

        for(QuadTree hijo : hijos){
            hijo.Obtener();
            Cuerpo act = hijo.getDato();
            if (act != null){
                dato.setMasa(dato.getMasa() + act.getMasa());
                nuePos = nuePos.add(act.getPosicion().mul(act.getMasa()));
                nueAcel = nueAcel.add(act.getAceleracion().mul(act.getMasa()));
                nueVel = nueVel.add(act.getVelocidad().mul(act.getMasa()));
            }
            hijo.Liberar();
        }

        nuePos = nuePos.mul(1 / dato.getMasa());
        nueAcel = nueAcel.mul(1 / dato.getMasa());
        nueVel = nueVel.mul(1 / dato.getMasa());

        dato.setPosicion(nuePos);
        dato.setAceleracion(nueAcel);
        dato.setVelocidad(nueVel);
        Liberar();
    }
    public List<QuadTree> getChildren(){
        return this.hijos;
    }
    public int getSize(){
        return this.tamEspacio;
    }
}

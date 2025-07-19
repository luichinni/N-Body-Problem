package dev.lordvi.estructuras;

import dev.lordvi.entidades.Cuerpo;
import dev.lordvi.entidades.Vector2;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class SpaceQuadTree {
    private Cuerpo dato = null;
    private Semaphore ocupado = new Semaphore(1);
    private double iniX, iniY, size;

    private SpaceQuadTree[][] hijos = null;

    public SpaceQuadTree(double iniX, double iniY, double size){
        this(iniX, iniY, size, null);
    }
    public SpaceQuadTree(double iniX, double iniY, double size, Cuerpo dato){
        this.iniX = iniX;
        this.iniY = iniY;
        this.size = size;
        this.dato = dato;
    }
    public double getSize(){
        return size;
    }
    public void setDato(Cuerpo c){
        dato = c;
    }
    public void Clear(){
        this.dato = null;
        this.hijos = null;
    }
    public Cuerpo getDato(){
        return dato;
    }
    private void Obtener(){
        try{
            ocupado.acquire();
        }catch (Exception e){
            throw new RuntimeException();
        }
    }
    private void Liberar(){
        ocupado.release();
    }
    public boolean Insertar(Cuerpo nueDato){
        boolean pudo = false;
        Obtener();
        if (this.dato != null && this.hijos == null && this.dato.mismaPosicion(nueDato)){// no guardo los cuerpos que están en la misma posicion
            Liberar();
            return pudo;
        }

        if (this.dato == null && hijos == null){
            this.dato = nueDato;
            Liberar();
            pudo = true;
        }else{
            if (hijos == null){
                Dividir();
                Liberar();
                InsertarEnHijos(this.dato);
            }else{
                Liberar();
            }
            pudo = InsertarEnHijos(nueDato);
            Obtener();
            RecalcularNodo();
            Liberar();
        }
        return pudo;
    }
    private void Dividir(){
        hijos = new SpaceQuadTree[2][2];
        double nueTam = this.size / 2;
        hijos[0][0] = new SpaceQuadTree(iniX, iniY, nueTam);
        hijos[0][1] = new SpaceQuadTree(iniX+nueTam, iniY, nueTam);
        hijos[1][0] = new SpaceQuadTree(iniX, iniY+nueTam, nueTam);
        hijos[1][1] = new SpaceQuadTree(iniX+nueTam, iniY+nueTam, nueTam);
    }
    private boolean InsertarEnHijos(Cuerpo c){
        double nTam = this.size / 2;
        int x = (c.getPosicion().x <= (iniX+nTam)) ? 0 : 1;
        int y = (c.getPosicion().y <= (iniY+nTam)) ? 0 : 1;
        return hijos[x][y].Insertar(c);
    }
    public List<SpaceQuadTree> getChildren(){
        LinkedList<SpaceQuadTree> listaRet = new LinkedList<>();

        if (hijos == null) return listaRet;

        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                listaRet.add(hijos[i][j]);
            }
        }

        return listaRet;
    }
    private void RecalcularNodo(){
        // quizas muy costoso?
        if (hijos == null) return;

        dato = new Cuerpo(0,0,0);

        Vector2 nuePos = new Vector2(0,0);
        Vector2 nueAcel = new Vector2(0, 0);
        Vector2 nueVel = new Vector2(0, 0);

        nuePos = nuePos.add(dato.getPosicion().mul(dato.getMasa()));
        nueAcel = nueAcel.add(dato.getAceleracion().mul(dato.getMasa()));
        nueVel = nueVel.add(dato.getVelocidad().mul(dato.getMasa()));

        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                hijos[i][j].Obtener();
                Cuerpo act = hijos[i][j].dato;
                if (act != null) {
                    dato.setMasa(dato.getMasa() + act.getMasa());
                    nuePos = nuePos.add(act.getPosicion().mul(act.getMasa()));
                    nueAcel = nueAcel.add(act.getAceleracion().mul(act.getMasa()));
                    nueVel = nueVel.add(act.getVelocidad().mul(act.getMasa()));
                }
                hijos[i][j].Liberar();
            }
        }

        nuePos = nuePos.mul(1 / dato.getMasa());
        nueAcel = nueAcel.mul(1 / dato.getMasa());
        nueVel = nueVel.mul(1 / dato.getMasa());

        dato.setPosicion(nuePos);
        dato.setAceleracion(nueAcel);
        dato.setVelocidad(nueVel);
    }
}

package dev.lordvi.estrategias;

import dev.lordvi.entidades.Cuerpo;
import dev.lordvi.entidades.Vector2;
import dev.lordvi.estructuras.QuadTree;
import dev.lordvi.estructuras.SpaceQuadTree;
import dev.lordvi.simulador.IEstrategiaSimulador;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;

public class MetodoBarnesHutWorker extends Thread {
    private static Semaphore fin = new Semaphore(1);
    private static CyclicBarrier barrera;
    private static ConcurrentLinkedQueue<Cuerpo> actual;
    private static ConcurrentLinkedQueue<Cuerpo> siguiente;
    private static int esperando = 0;

    public static void setup(int P, Cuerpo[] cuerpos) throws Exception {
        barrera = new CyclicBarrier(P);
        actual = new ConcurrentLinkedQueue<>(Arrays.stream(cuerpos).toList());
        siguiente = new ConcurrentLinkedQueue<>();
    }

    private QuadTree qt;
    private int duracion, tamPaso;
    private double critApertura;
    public MetodoBarnesHutWorker(QuadTree qt, double critApertura, int duracion, int tamPaso){
        this.qt = qt;
        this.duracion = duracion;
        this.tamPaso = tamPaso;
        this.critApertura = critApertura;
    }

    @Override
    public void run() {
        Cuerpo act = null;
        for (int tiempo = 0; tiempo <= this.duracion; tiempo += this.tamPaso) {
            // armo arbol
            while ((act = actual.poll()) != null) {
                // armo arbol
                if (qt.Insertar(act)) siguiente.add(act); // no guardo los cuerpos que están en la misma posicion
            }
            EsperarBarrera();
            // proceso arbol
            while ((act = actual.poll()) != null) {
                act = act.clonar();
                calcularFuerza(qt, act);
                act.calcularAceleracion();
                act.calcularVelocidad(this.tamPaso);
                act.calcularPosicion(this.tamPaso);
            }
            EsperarBarrera();
        }
    }

    private void calcularFuerza(QuadTree nodo, Cuerpo act){
        Cuerpo cNodo = nodo.getDato();
        if (cNodo == null) return;
        if ((nodo.getSize()/act.getDistancia(cNodo))<critApertura) {
            act.addFuerza(act.fuerzaEntre(cNodo));
        }else{
            List<QuadTree> hijos;
            if ((hijos = nodo.getChildren()) != null){
                for(QuadTree h : hijos){
                    calcularFuerza(h, act);
                }
            }
        }
    }

    private void EsperarBarrera(){
        try {
            fin.acquire();
            if (esperando == barrera.getParties()-1) {
                actual = siguiente;
                siguiente = new ConcurrentLinkedQueue<>();
                esperando = 0;
            } else {
                esperando++;
            }
            fin.release();
            barrera.await();
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
    }
}

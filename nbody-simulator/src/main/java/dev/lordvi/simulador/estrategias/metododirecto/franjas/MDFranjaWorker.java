package dev.lordvi.simulador.estrategias.metododirecto.franjas;

import dev.lordvi.simulador.entidades.AlgoritmoSimulador;
import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.entidades.Vector2;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;

public class MDFranjaWorker extends Thread{

    private AlgoritmoSimulador context;
    private int id, duracion, delta, p;

    private static Semaphore s_fin = new Semaphore(1);

    private static CyclicBarrier s_barrera;
    private static Vector2[][] s_fuerzas; // matriz thread safe segun lo que sé

    public MDFranjaWorker(AlgoritmoSimulador context, int id, int p, int duracion, int delta) {
        this.context = context;
        this.id = id; // nro de proceso e/ 0 y p
        this.p = p; // procesos totales que hay
        this.duracion = duracion;
        this.delta = delta;
    }

    public static void setWaitBarrier(int maxP) {
        s_barrera = new CyclicBarrier(maxP);
    }

    public static void setMatrixSize(int c) {
        s_fuerzas = new Vector2[c][c];
        for (int i = 0; i < c*c; i++) {
            s_fuerzas[i%c][i/c] = new Vector2(0, 0);
        }
    }

    @Override
    public void run() {
        // para acceder a los cuerpos asignados voy a usar
        // id + (p * n_iteracion)
        int tiempo = 0;
        do {
            CalcularFuerzas();
            esperarBarrera();
            CalcularCuerpos();
            esperarBarrera();
            tiempo += delta;
            comprobarPausa();
        } while(!context.isStopped() && tiempo < duracion);
    }

    private void CalcularFuerzas() {
        int idx = id;
        int iteracion = 0;
        Cuerpo[] cuerpos = context.getCuerpos();
        while (!context.isStopped() && idx < cuerpos.length) {
            for (int i = idx + 1; i < cuerpos.length; i++) {
                s_fuerzas[i][idx] = cuerpos[i].fuerzaEntre(cuerpos[idx]);
                s_fuerzas[idx][i] = s_fuerzas[i][idx];
            }
            iteracion++;
            idx = id+(p*iteracion);
        }
    }

    private void CalcularCuerpos() {
        int idx = id;
        int iteracion = 0;
        Cuerpo[] cuerpos = context.getCuerpos();
        while (!context.isStopped() && idx < cuerpos.length) {
            Vector2 f_neta = new Vector2(0, 0);
            for (int i = 0; i < cuerpos.length; i++) {
                f_neta = f_neta.add(s_fuerzas[idx][i]);
            }

            Cuerpo newCuerpo = cuerpos[idx].clonar();
            newCuerpo.setFuerza(f_neta);
            newCuerpo.calcularAceleracion();
            newCuerpo.calcularVelocidad(delta);
            newCuerpo.calcularPosicion(delta);

            context.setCuerpo(idx, newCuerpo);
            iteracion++;
            idx = id + (p * iteracion);
        }
    }

    private void comprobarPausa(){
        if (context.isPaused()) {
            Object lock = context.getPauseLock();
            synchronized (lock) {
                try {
                    while (context.isPaused()) {
                        lock.wait();
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e.getMessage());
                }
            }
        }
    }

    private void esperarBarrera() {
        try {
            s_barrera.await();
            if (id==0){
                new Thread(()-> context.notificarPaso()).start();
            }
        } catch (InterruptedException | BrokenBarrierException e) {
            throw new RuntimeException(e);
        }
    }
}

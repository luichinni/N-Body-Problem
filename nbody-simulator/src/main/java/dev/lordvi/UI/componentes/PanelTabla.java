package dev.lordvi.UI.componentes;

import dev.lordvi.simulador.entidades.Cronometro;
import dev.lordvi.simulador.interfaces.IObserver;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class PanelTabla implements IObserver<List<Cronometro>> {

    private JTable tabla;
    private DefaultTableModel modelo;

    private List<Integer> threads = new ArrayList<>();
    private List<Double> speedup = new ArrayList<>();
    private List<Double> eficiencia = new ArrayList<>();

    private Double tiempoSecuencial = null;

    public PanelTabla() {
        // Columnas: Threads, Tiempo, SpeedUp, Eficiencia
        String[] columnas = {"Threads", "Tiempo (ms)", "SpeedUp", "Eficiencia"};
        modelo = new DefaultTableModel(columnas, 0); // 0 filas iniciales

        tabla = new JTable(modelo);
    }

    public JTable getTabla() {
        return tabla;
    }

    public void reset() {
        threads.clear();
        speedup.clear();
        eficiencia.clear();
        tiempoSecuencial = null;

        modelo.setRowCount(0); // limpia la tabla
    }

    @Override
    public void onChange(List<Cronometro> cList) {
        if (cList.isEmpty())
            return;

        SwingUtilities.invokeLater(() -> actualizar(cList));
    }

    private void actualizar(List<Cronometro> cList) {
        Cronometro c = cList.get(cList.size() - 1);

        int t = c.getCantProcesos();
        double tiempo = c.getTimeMS();

        // Evita duplicados
        if (!threads.isEmpty() && threads.get(threads.size() - 1) == t)
            return;

        if (t == 1)
            tiempoSecuencial = tiempo;

        if (tiempoSecuencial == null)
            return;

        double tSafe = Math.max(tiempo, 1e-6);
        double sp = round(tiempoSecuencial / tSafe, 6);
        double ef = round(sp / t, 6);

        threads.add(t);
        speedup.add(sp);
        eficiencia.add(ef);

        // Agregar nueva fila a la tabla
        Object[] fila = {t, round(tiempo, 2), sp, ef};
        modelo.addRow(fila);
    }

    private double round(double d, int decimales) {
        BigDecimal bd = new BigDecimal(d).setScale(decimales, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
}
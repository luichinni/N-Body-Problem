package dev.lordvi.UI.componentes;

import dev.lordvi.simulador.entidades.Cronometro;
import dev.lordvi.simulador.interfaces.IObserver;
import org.knowm.xchart.XChartPanel;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class PanelGraficos
        implements IObserver<List<Cronometro>> {

    private XYChart chart;
    private XChartPanel<XYChart> chartPanel;

    private List<Integer> threads = new ArrayList<>();
    private List<Double> speedup = new ArrayList<>();
    private List<Double> eficiencia = new ArrayList<>();

    private Double tiempoSecuencial = null;

    public PanelGraficos() {

        chart = new XYChartBuilder()
                .width(600)
                .height(400)
                .title("SpeedUp y Eficiencia")
                .xAxisTitle("Threads")
                .yAxisTitle("Valor")
                .build();

        // Datos iniciales dummy (evita error de XChart)
        List<Integer> xInit = new ArrayList<>();
        xInit.add(0);

        List<Double> yInit = new ArrayList<>();
        yInit.add(0.0);

        chart.addSeries("SpeedUp", xInit, yInit);
        chart.addSeries("Eficiencia", xInit, yInit);

        chartPanel = new XChartPanel<>(chart);
    }

    public XChartPanel<XYChart> getChartPanel(){
        return chartPanel;
    }

    @Override
    public void onChange(List<Cronometro> cList) {

        if(cList.isEmpty())
            return;

        SwingUtilities.invokeLater(() -> actualizar(cList));
    }

    public void reset() {

        threads.clear();
        speedup.clear();
        eficiencia.clear();

        tiempoSecuencial = null;

        // Series vacías pero válidas
        chart.updateXYSeries(
                "SpeedUp",
                new ArrayList<>(List.of(0)),
                new ArrayList<>(List.of(0.0)),
                null
        );

        chart.updateXYSeries(
                "Eficiencia",
                new ArrayList<>(List.of(0)),
                new ArrayList<>(List.of(0.0)),
                null
        );

        chartPanel.repaint();
    }

    private void actualizar(List<Cronometro> cList){

        Cronometro c = cList.get(cList.size()-1);

        int t = c.getCantProcesos();
        double tiempo = c.getTimeMS();

        if(!threads.isEmpty() && threads.getLast() == t)
            return;

        if(t == 1)
            tiempoSecuencial = tiempo;

        if(tiempoSecuencial == null)
            return;

        double sp = tiempoSecuencial / Math.max(tiempo, 1e-6);
        double ef = sp / t;

        threads.add(t);
        speedup.add(sp);
        eficiencia.add(ef);

        chart.updateXYSeries("SpeedUp", threads, speedup, null);
        chart.updateXYSeries("Eficiencia", threads, eficiencia, null);

        System.out.println("Repinta");

        chartPanel.repaint();
    }
}
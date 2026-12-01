package dev.lordvi.UI.componentes;

import dev.lordvi.simulador.entidades.Cronometro;
import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.interfaces.IObserver;

import javax.swing.*;
import java.util.List;

public class StatusBar {
    private JLabel label;

    private final IObserver<List<Cronometro>> cronObs = data -> {
        SwingUtilities.invokeLater(() -> {
            iteraciones = 0;
            label.setText("Simulaciones completadas: " +
                    data.size() + " | Último: " +
                    (data.isEmpty() ? "0.00 ms" : String.format("%.2f ms", data.get(data.size() - 1).getTimeMS())));
        });
    };

    private int iteraciones = 0;
    private final IObserver<List<Cuerpo>> snapObs = cuerpos -> {
        SwingUtilities.invokeLater(() -> {
            iteraciones++;
            label.setText("[" + iteraciones + "] Simulacion corriendo: "+ cuerpos.size() + " cuerpos");
        });
    };

    public StatusBar() {
        label = new JLabel();
        label.setText("Sin simulación");
    }

    public JLabel getLabel() {
        return label;
    }

    public IObserver<List<Cronometro>> getCronObs() {
        return cronObs;
    }

    public IObserver<List<Cuerpo>> getSnapObs() {
        return snapObs;
    }
}

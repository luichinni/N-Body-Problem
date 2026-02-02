package dev.lordvi.UI.componentes;

import dev.lordvi.simulador.entidades.Cuerpo;

import javax.swing.*;
import java.awt.*;

public class PanelCuerpo extends JPanel {

    private final Cuerpo cuerpo;
    private JButton btnEliminar;

    public PanelCuerpo(Cuerpo cuerpo) {
        this.cuerpo = cuerpo;

        setLayout(new FlowLayout(FlowLayout.LEFT));

        JLabel label = new JLabel(info());
        btnEliminar = new JButton("\uD83D\uDDD1\uFE0F");

        add(btnEliminar);
        add(label);
    }

    public void setOnDelete(Runnable onDelete) {
        btnEliminar.addActionListener(e -> onDelete.run());
    }

    private String info() {
        return String.format(
                "x: %.2f ; y: %.2f ; masa: %.2f",
                cuerpo.getPosicion().x, cuerpo.getPosicion().y, cuerpo.getMasa()
        );
    }

    public void actualizar() {
        ((JLabel)getComponent(0)).setText(info());
    }

}

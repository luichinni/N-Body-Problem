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

        this.setBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY)
        );
    }

    private Runnable onDelete;
    public void runDelete() { onDelete.run(); }
    public void setOnDelete(Runnable onDelete) {
        this.onDelete = onDelete;
        btnEliminar.addActionListener(e -> onDelete.run());
    }

    private String info() {
        return String.format(
                "Pos: (%.2f ; %.2f) || Masa: %.2f || Vel: (%.2f ; %.2f) || Acel: (%.2f ; %.2f)",
                cuerpo.getPosicion().x, cuerpo.getPosicion().y, cuerpo.getMasa(),
                cuerpo.getVelocidad().x, cuerpo.getVelocidad().y,
                cuerpo.getAceleracion().x, cuerpo.getAceleracion().y
        );
    }

    public void actualizar() {
        ((JLabel)getComponent(0)).setText(info());
    }

}

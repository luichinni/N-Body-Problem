package dev.lordvi.UI.componentes;

import dev.lordvi.simulador.entidades.Vector2;

import javax.swing.*;
import java.awt.*;

public class NuevoCuerpoDialog extends JDialog {

    private JTextField txtX = new JTextField("0", 10);
    private JTextField txtY = new JTextField("0",10);
    private JTextField txtMasa = new JTextField("0",10);
    private JTextField txtVX = new JTextField("0",10);
    private JTextField txtVY = new JTextField("0",10);
    private JTextField txtAX = new JTextField("0",10);
    private JTextField txtAY = new JTextField("0",10);

    private boolean aceptado = false;

    public NuevoCuerpoDialog(JFrame parent) {
        super(parent, "Nuevo cuerpo", true);

        JPanel content = (JPanel) getContentPane();
        content.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );

        content.setLayout(new GridLayout(8, 2, 5, 5));

        content.add(new JLabel("Coord X:"));
        content.add(txtX);
        content.add(new JLabel("Coord Y:"));
        content.add(txtY);
        content.add(new JLabel("Masa:"));
        content.add(txtMasa);
        content.add(new JLabel("Velocidad X:"));
        content.add(txtVX);
        content.add(new JLabel("Velocidad Y:"));
        content.add(txtVY);
        content.add(new JLabel("Aceleración X:"));
        content.add(txtAX);
        content.add(new JLabel("Aceleración Y:"));
        content.add(txtAY);

        JButton btnAceptar = new JButton("Aceptar");
        JButton btnCancelar = new JButton("Cancelar");

        btnAceptar.addActionListener(e -> {
            try {
                Double.parseDouble(txtX.getText());
                Double.parseDouble(txtY.getText());
                Double.parseDouble(txtMasa.getText());
                Double.parseDouble(txtVX.getText());
                Double.parseDouble(txtVY.getText());
                Double.parseDouble(txtAX.getText());
                Double.parseDouble(txtAY.getText());
                aceptado = true;
            }catch (Exception ex) {
                aceptado = false;
            }

            if (aceptado) {
                setVisible(false);
            } else {
                JOptionPane.showMessageDialog(this, "Solo ingresar números!");
            }

        });

        btnCancelar.addActionListener(e -> setVisible(false));

        content.add(btnAceptar);
        content.add(btnCancelar);

        pack();
        setLocationRelativeTo(parent);
    }

    public boolean isAceptado() {
        return aceptado;
    }

    public double getXCoord() {
        return Double.parseDouble(txtX.getText());
    }

    public double getYCoord() {
        return Double.parseDouble(txtY.getText());
    }

    public double getMasa() { return Double.parseDouble(txtMasa.getText()); }

    public Vector2 getVelocidad() {
        return new Vector2(Double.parseDouble(txtVX.getText()),Double.parseDouble(txtVY.getText()));
    }

    public Vector2 getAceleracion() {
        return new Vector2(Double.parseDouble(txtAX.getText()),Double.parseDouble(txtAY.getText()));
    }


}

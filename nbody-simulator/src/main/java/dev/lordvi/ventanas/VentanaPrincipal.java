package dev.lordvi.ventanas;
import com.formdev.flatlaf.intellijthemes.FlatDraculaIJTheme;

import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame{

    public VentanaPrincipal(){
        super("Parallel N-Body-Problem Simulator");
        setDefaultCloseOperation(EXIT_ON_CLOSE); // para cerrar
        setLocationRelativeTo(null);
        FlatDraculaIJTheme.setup(); // para el estilo

        // tamaño de un cuarto de pantalla
        int ancho = Toolkit.getDefaultToolkit().getScreenSize().width/2;
        int alto = Toolkit.getDefaultToolkit().getScreenSize().height/2;
        setSize(ancho, alto);
        // centro de la pantalla
        setLocation(ancho/2,alto/2);

        setResizable(true);

        agregarOpciones();
        agregarMenuCuerpos();
        agregarGraficos();

        setVisible(true);
    }

    private void agregarOpciones(){
        JPanel panel = new JPanel();

        //JButton addButton = new JButton("Agregar círculo");
        //panel.add(addButton);

        JLabel lb = new JLabel("TERMINADO");
        panel.add(lb);

        add(panel);
    }

    private void agregarMenuCuerpos(){

    }

    public void agregarGraficos(){

    }

}

package dev.lordvi.UI;

import dev.lordvi.UI.componentes.NuevoCuerpoDialog;
import dev.lordvi.UI.componentes.PanelCanvas;
import dev.lordvi.UI.componentes.PanelCuerpo;
import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.viejoborrar.MetodoDirecto;
import dev.lordvi.simulador.interfaces.IAlgoritmoSimulador;
import dev.lordvi.viejoborrar.Simulador;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class VistaPrincipal extends JFrame {
    private JPanel PanelPrincipal;
    private JComboBox algoritmoSelect;
    private JCheckBox mostrarSimulaciónCheckBox;
    private JSpinner cantProcesos;
    private JButton agregarCuerpoButton;
    private JSplitPane DivisorPrincipal;
    private JSplitPane DivisorGraficos;
    private JSplitPane DivisorConfig;
    private JPanel ListaCuerpos;
    private JScrollPane ScrollCuerpos;
    private JSpinner TiempoSpinner;
    private JSpinner PasoSpinner;
    private JLabel procesosLbl;
    private JLabel tiempoLbl;
    private JLabel pasoLbl;
    private JButton randomButton;
    private JButton borrarTodosButton;
    private JButton exportarJSONButton;
    private JButton cargarJSONButton;
    private JPanel canvasContainer;
    private JPanel graphicsContainer;
    private JButton iniciarSimulaciónButton;

    private PanelCanvas panelCanvas;


    private Simulador _sim;

    public VistaPrincipal(Simulador sim) {
        this._sim = sim;
        Configuracion();
    }

    private void Configuracion() {
        // Contenido
        setContentPane(PanelPrincipal);
        setTitle("Parallel N-Body-Problem Simulator");
        int ancho = Toolkit.getDefaultToolkit().getScreenSize().width/2;
        int alto = Toolkit.getDefaultToolkit().getScreenSize().height/2;
        setSize(ancho, alto);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        // Manejo UI
        panelCanvas = new PanelCanvas();
        panelCanvas.setPreferredSize(new Dimension(1024,1024));
        canvasContainer.setLayout(new BorderLayout());
        canvasContainer.add(panelCanvas, BorderLayout.CENTER);
        _sim.setOnSnapshot(snap -> SwingUtilities.invokeLater(() -> {
            panelCanvas.setSnapshot(snap);

        }));

        cantProcesos.setModel(new SpinnerNumberModel(1, 1, 1, 1));
        cantProcesos.addChangeListener((changeEvent) -> {
            _sim.setCantMaxProcesos((int) cantProcesos.getValue());
        });
        _sim.setCantMaxProcesos((int) cantProcesos.getValue());

        TiempoSpinner.setModel(new SpinnerNumberModel(100, 1, null, 1));
        PasoSpinner.setModel(new SpinnerNumberModel(5, 1, null, 1));
        TiempoSpinner.addChangeListener((changeEvent) -> {
            _sim.setDuracion((int) TiempoSpinner.getValue());
        });
        PasoSpinner.addChangeListener((changeEvent) -> {
            _sim.setTamPasos((int) PasoSpinner.getValue());
        });


        algoritmoSelect.addItem(new MetodoDirecto());
        algoritmoSelect.addItemListener((itemEvent) -> {
            _sim.setAlgoritmo((IAlgoritmoSimulador) itemEvent.getItem());
            System.out.println(itemEvent.getItem());
        });
        _sim.setAlgoritmo((IAlgoritmoSimulador) algoritmoSelect.getItemAt(0));

        agregarCuerpoButton.addActionListener((actionEvent) -> {
            NuevoCuerpoDialog dialog = new NuevoCuerpoDialog(this);
            dialog.setVisible(true);

            if(dialog.isAceptado()) {
                agregarCuerpo(new Cuerpo(
                        dialog.getXCoord(),
                        dialog.getYCoord(),
                        dialog.getMasa()
                ));
                cantProcesos.setModel(new SpinnerNumberModel(1, 1, _sim.getCantCuerpos(), 1));
            }
        });

        randomButton.addActionListener((actionEvent) -> {
            String rta = JOptionPane.showInputDialog(
                    this,
                    "¿Cuantos cuerpos deseas generar?"
            );
            if (rta == null) return;

            int cant = Integer.parseInt(rta);
            for(Cuerpo c : _sim.generateRandomBodies(cant)){
                agregarCuerpo(c);
            }
            cantProcesos.setModel(new SpinnerNumberModel(1, 1, _sim.getCantCuerpos(), 1));
            cantProcesos.setValue(1);
        });

        borrarTodosButton.addActionListener((actionEvent) -> {
            int rta = JOptionPane.showConfirmDialog(
                    this,
                    "¿Seguro que querés borrar todos los cuerpos?",
                    "Borrar Cuerpos",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (rta != JOptionPane.YES_OPTION) return;

            ListaCuerpos.removeAll();
            ListaCuerpos.revalidate();
            ListaCuerpos.repaint();
            _sim.setBodies(new ArrayList<>());
            cantProcesos.setModel(new SpinnerNumberModel(1, 1, 1, 1));
            cantProcesos.setValue(1);
        });

        iniciarSimulaciónButton.addActionListener((actionEvent) -> {
            new Thread(() -> _sim.Ejecutar(), "SimulacionThread").start();
            iniciarSimulaciónButton.setEnabled(false);
        });

        // Panel dinamico de cuerpos
        ListaCuerpos = new JPanel();
        ListaCuerpos.setLayout(new BoxLayout(ListaCuerpos, BoxLayout.Y_AXIS));
        ScrollCuerpos.setViewportView(ListaCuerpos);

        this.setVisible(true);

        SwingUtilities.invokeLater(() -> DivisorPrincipal.setDividerLocation(0.70));
        SwingUtilities.invokeLater(() -> DivisorConfig.setDividerLocation(0.70));


    }

    public void agregarCuerpo(Cuerpo c) {
        _sim.addBody(c);
        PanelCuerpo pc = new PanelCuerpo(c);
        pc.setOnDelete(() -> {eliminarCuerpo(c.getId(), pc);});
        ListaCuerpos.add(pc);
        ListaCuerpos.revalidate();
        ListaCuerpos.repaint();
    }

    public void eliminarCuerpo(int idCuerpo, PanelCuerpo pc) {
        _sim.removeBody(idCuerpo);
        ListaCuerpos.remove(pc);
        ListaCuerpos.revalidate();
        ListaCuerpos.repaint();
    }
}

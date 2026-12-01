package dev.lordvi.UI;

import dev.lordvi.UI.componentes.*;
import dev.lordvi.simulador.entidades.*;
import dev.lordvi.simulador.estrategias.metododirecto.bloques.MDxBloques;
import dev.lordvi.simulador.estrategias.metododirecto.franjas.MDxFranjas;
import dev.lordvi.simulador.utils.CSVLoader;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Random;

public class VistaPrincipal extends JFrame {
    private JPanel PanelPrincipal;
    private JComboBox algoritmoSelect;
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
    private JButton exportarCSVButton;
    private JButton cargarCSVButton;
    private JPanel canvasContainer;
    private JPanel graphicsContainer;
    private JButton iniciarSimulacionButton;
    private JButton pausarButton;
    private JButton stopButton;
    private JButton resumeButton;
    private JScrollPane tableContainer;
    private JPanel statusBarContainer;

    private PanelGraficos panelGraficos;

    private PanelCanvas panelCanvas;

    private PanelTabla panelTabla;

    private Simulador _sim;
    private int ultimaCantidadRandom = 10;

    private AlgoritmoSimulador algoritmoActual;

    private SnapshotMonitor<java.util.List<Cuerpo>> snapshotMonitor;
    private SnapshotMonitor<List<Cronometro>> cronometroMonitor;

    private StatusBar sb;

    public VistaPrincipal() {
        if (PanelPrincipal == null) {
            inicializarComponentesManual();
        }
        setContentPane(PanelPrincipal);

        Configuracion();

        setVisible(true);
    }

    /**
     * Inicializa la interfaz Swing estándar cuando el proyecto se compila fuera de
     * IntelliJ GUI Designer (por ejemplo con javac o Maven directamente).
     */
    private void inicializarComponentesManual() {
        PanelPrincipal = new JPanel(new BorderLayout());

        // Toolbar superior
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);

        iniciarSimulacionButton = new JButton("Iniciar Simulación");
        resumeButton = new JButton("Reanudar");
        pausarButton = new JButton("Pausar");
        stopButton = new JButton("Detener");
        cargarCSVButton = new JButton("Cargar CSV");
        exportarCSVButton = new JButton("Exportar CSV");
        borrarTodosButton = new JButton("Borrar Todos");
        randomButton = new JButton("Agregar Random");
        agregarCuerpoButton = new JButton("Agregar Cuerpo");

        toolbar.add(iniciarSimulacionButton);
        toolbar.add(resumeButton);
        toolbar.add(pausarButton);
        toolbar.add(stopButton);
        toolbar.addSeparator(new Dimension(20, 10));
        toolbar.add(cargarCSVButton);
        toolbar.add(exportarCSVButton);
        toolbar.addSeparator(new Dimension(10, 10));
        toolbar.add(borrarTodosButton);
        toolbar.add(randomButton);
        toolbar.add(agregarCuerpoButton);

        // Panel izquierdo: gráfico SpeedUp/Eficiencia arriba, canvas + tabla abajo
        graphicsContainer = new JPanel(new BorderLayout());
        graphicsContainer.setBorder(BorderFactory.createLoweredBevelBorder());

        canvasContainer = new JPanel(new BorderLayout());
        canvasContainer.setMinimumSize(new Dimension(100, 100));

        tableContainer = new JScrollPane();

        JSplitPane divisorInferior = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, canvasContainer, tableContainer);
        divisorInferior.setResizeWeight(0.5);

        DivisorGraficos = new JSplitPane(JSplitPane.VERTICAL_SPLIT, graphicsContainer, divisorInferior);
        DivisorGraficos.setDividerSize(10);
        DivisorGraficos.setResizeWeight(0.45);

        // Panel derecho: Configuración arriba, lista de Cuerpos abajo
        JPanel configInner = new JPanel();
        configInner.setLayout(new BoxLayout(configInner, BoxLayout.Y_AXIS));
        configInner.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel algoLbl = new JLabel("Algoritmo");
        algoLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        algoritmoSelect = new JComboBox<>();
        algoritmoSelect.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        algoritmoSelect.setAlignmentX(Component.LEFT_ALIGNMENT);

        procesosLbl = new JLabel("Procesos");
        procesosLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        cantProcesos = new JSpinner();
        cantProcesos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cantProcesos.setAlignmentX(Component.LEFT_ALIGNMENT);

        tiempoLbl = new JLabel("Tiempo simulación");
        tiempoLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        TiempoSpinner = new JSpinner();
        TiempoSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        TiempoSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);

        pasoLbl = new JLabel("Tamaño de paso");
        pasoLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        PasoSpinner = new JSpinner();
        PasoSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        PasoSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);

        configInner.add(algoLbl);
        configInner.add(algoritmoSelect);
        configInner.add(Box.createVerticalStrut(6));
        configInner.add(procesosLbl);
        configInner.add(cantProcesos);
        configInner.add(Box.createVerticalStrut(6));
        configInner.add(tiempoLbl);
        configInner.add(TiempoSpinner);
        configInner.add(Box.createVerticalStrut(6));
        configInner.add(pasoLbl);
        configInner.add(PasoSpinner);

        JScrollPane scrollConfig = new JScrollPane(configInner);
        scrollConfig.setBorder(BorderFactory.createTitledBorder("Configuración"));

        ListaCuerpos = new JPanel();
        ListaCuerpos.setLayout(new BoxLayout(ListaCuerpos, BoxLayout.Y_AXIS));
        ScrollCuerpos = new JScrollPane(ListaCuerpos);
        ScrollCuerpos.setBorder(BorderFactory.createTitledBorder("Cuerpos"));

        DivisorConfig = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollConfig, ScrollCuerpos);
        DivisorConfig.setResizeWeight(0.35);

        DivisorPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, DivisorGraficos, DivisorConfig);
        DivisorPrincipal.setDividerSize(10);
        DivisorPrincipal.setResizeWeight(0.7);

        // Barra de estado inferior
        statusBarContainer = new JPanel(new BorderLayout());
        statusBarContainer.setBorder(BorderFactory.createLoweredBevelBorder());

        PanelPrincipal.add(toolbar, BorderLayout.NORTH);
        PanelPrincipal.add(DivisorPrincipal, BorderLayout.CENTER);
        PanelPrincipal.add(statusBarContainer, BorderLayout.SOUTH);
    }

    private void Configuracion() {
        configurarVentana();
        configurarCanvas();
        configurarGraficos();
        configurarTabla();
        configurarAlgoritmos();
        configurarStatusBar();
        configurarEventos();
        configurarSimulador();

    }

    private void configurarStatusBar() {
        sb = new StatusBar();
        statusBarContainer.add(sb.getLabel(), BorderLayout.CENTER);
    }

    private void configurarTabla() {
        panelTabla = new PanelTabla();
        tableContainer.setViewportView(panelTabla.getTabla());
    }

    private void configurarSimulador() {
        snapshotMonitor = new SnapshotMonitor<>();
        cronometroMonitor = new SnapshotMonitor<>();
        _sim = new Simulador(snapshotMonitor, cronometroMonitor);
        snapshotMonitor.subscribe(panelCanvas);
        snapshotMonitor.subscribe(sb.getSnapObs());
        cronometroMonitor.subscribe(sb.getCronObs());
        cronometroMonitor.subscribe(panelTabla);
        cronometroMonitor.subscribe(panelGraficos);
    }

    private void configurarAlgoritmos() {
        algoritmoSelect.removeAllItems();
        algoritmoSelect.addItem("Método Directo por Bloques");
        algoritmoSelect.addItem("Método Directo por Franjas");
    }

    private void configurarVentana() {
        // El .form genera PanelPrincipal automáticamente

        setTitle("Parallel N-Body Problem Simulator");

        // Tamaño inicial --> un cuarto de pantalla
        int ancho = Toolkit.getDefaultToolkit()
                .getScreenSize().width / 2;

        int alto = Toolkit.getDefaultToolkit()
                .getScreenSize().height / 2;

        setSize(ancho, alto);

        // Esto centra la ventana?
        setLocationRelativeTo(null);

        // Cerrar aplicación
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setMinimumSize(new Dimension(900,600));

        setResizable(true);

        ListaCuerpos.setLayout(
                new BoxLayout(ListaCuerpos, BoxLayout.Y_AXIS)
        );

        cantProcesos.setValue(1);
        TiempoSpinner.setValue(2000);
        PasoSpinner.setValue(10);
    }

    private void configurarCanvas(){

        panelCanvas = new PanelCanvas();

        panelCanvas.setPreferredSize(new Dimension(1024,1024));

        canvasContainer.setLayout(new BorderLayout());

        canvasContainer.add(panelCanvas, BorderLayout.CENTER);
    }

    private void configurarGraficos() {

        panelGraficos = new PanelGraficos();

        graphicsContainer.setLayout(new BorderLayout());

        graphicsContainer.add(
                panelGraficos.getChartPanel(),
                BorderLayout.CENTER
        );
    }

    private void configurarEventos() {
        agregarCuerpoButton.addActionListener(e -> {
            NuevoCuerpoDialog dialog = new NuevoCuerpoDialog(this);
            dialog.setVisible(true);
            if(dialog.isAceptado()) {
                Cuerpo c = new Cuerpo(
                        dialog.getXCoord(),
                        dialog.getYCoord(),
                        dialog.getMasa(),
                        dialog.getVelocidad(),
                        dialog.getAceleracion()
                );
                agregarCuerpo(c);
                actualizarSpinnerProcesos();
            }
        });

        randomButton.addActionListener(e -> {

            String input = JOptionPane.showInputDialog(
                    this,
                    "Cantidad de cuerpos a generar:",
                    ultimaCantidadRandom
            );

            if (input == null)
                return; // Cancelado

            int cantidad;

            try {
                cantidad = Integer.parseInt(input);

                if (cantidad <= 0)
                    throw new NumberFormatException();

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Ingrese un número válido mayor a 0",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            ultimaCantidadRandom = cantidad;

            SwingUtilities.invokeLater(() -> {
                Random r = new Random();

                int width = Math.max(canvasContainer.getWidth(), 400);
                int height = Math.max(canvasContainer.getHeight(), 400);

                // Centro de generación
                double centroX = width / 2.0;
                double centroY = height / 2.0;

                // Radio de la galaxia (45% del lado menor del canvas)
                double radioMax = Math.min(width, height) * 0.45;
                double radioMin = Math.max(25.0, radioMax * 0.12);

                // Cuerpo central masivo (5e11 kg -> con G real, v_orb ~ 0.58 m/s a r=100 m)
                double masaCentral = 5.0e11;
                Cuerpo centro = new Cuerpo(
                        centroX,
                        centroY,
                        masaCentral,
                        new Vector2(0, 0),
                        new Vector2(0, 0)
                );

                agregarCuerpo(centro);

                // Generación radial tipo "galaxia" con velocidades orbitales keplerianas v = sqrt(G*M/r)
                for (int i = 1; i < cantidad; i++) {

                    double angulo = r.nextDouble() * 2 * Math.PI;

                    // Distribución radial entre radioMin y radioMax
                    double radio = radioMin + (radioMax - radioMin) * Math.sqrt(r.nextDouble());

                    double x = centroX + radio * Math.cos(angulo);
                    double y = centroY + radio * Math.sin(angulo);

                    // Masas menores que el cuerpo central para mantener órbitas estables
                    double masa = 1.0e6 + r.nextDouble() * 9.0e7;

                    // Velocidad tangencial kepleriana (sentido antihorario)
                    double vOrb = Math.sqrt(Cuerpo.G * masaCentral / radio);
                    double vx = -vOrb * Math.sin(angulo);
                    double vy =  vOrb * Math.cos(angulo);

                    Cuerpo c = new Cuerpo(
                            x,
                            y,
                            masa,
                            new Vector2(vx, vy),
                            new Vector2(0, 0)
                    );

                    agregarCuerpo(c);
                }

                panelCanvas.resetVista();
                panelCanvas.onChange(List.copyOf(_sim.getCuerpos()));
                actualizarSpinnerProcesos();
            });
        });

        iniciarSimulacionButton.addActionListener(e -> {

            if (_sim.getCuerpos().isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Agregue al menos un cuerpo antes de iniciar la simulación",
                        "Aviso",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            panelGraficos.reset();
            panelTabla.reset();
            panelCanvas.resetVista();

            stopButton.setEnabled(true);
            resumeButton.setEnabled(true);
            pausarButton.setEnabled(true);

            iniciarSimulacionButton.setEnabled(false);

            sb.getLabel().setText("Iniciando Simulación");

            new Thread(() -> {

                _sim.ejecutar(
                        (Integer) cantProcesos.getValue(),
                        (Integer) TiempoSpinner.getValue(),
                        (Integer) PasoSpinner.getValue(),
                        (cuerposArr, procesos, duracion, paso) -> {

                            String seleccionado =
                                    (String) algoritmoSelect.getSelectedItem();

                            switch (seleccionado) {

                                case "Método Directo por Bloques":
                                    algoritmoActual = new MDxBloques(
                                            cuerposArr,
                                            procesos,
                                            duracion,
                                            paso
                                    );
                                    return algoritmoActual;

                                case "Método Directo por Franjas":
                                    algoritmoActual = new MDxFranjas(
                                            cuerposArr,
                                            procesos,
                                            duracion,
                                            paso
                                    );
                                    return algoritmoActual;

                                default:
                                    throw new RuntimeException(
                                            "No hay un algoritmo seleccionado"
                                    );
                            }
                        }
                );

                SwingUtilities.invokeLater(() -> {
                    iniciarSimulacionButton.setEnabled(true);
                    stopButton.setEnabled(false);
                    resumeButton.setEnabled(false);
                    pausarButton.setEnabled(false);
                    JOptionPane.showMessageDialog(
                        this,
                        "Simulación finalizada correctamente",
                        "Simulación terminada",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    sb.getLabel().setText("Simulación finalizada");
                });

            }).start();

        });

        pausarButton.setEnabled(false);
        pausarButton.addActionListener(e -> {

            if(algoritmoActual != null)
                algoritmoActual.pause();

            sb.getLabel().setText("Simulación pausada");

        });

        resumeButton.setEnabled(false);
        resumeButton.addActionListener(e -> {

            if(algoritmoActual != null)
                algoritmoActual.resume();

            sb.getLabel().setText("Simulación reanudada");

        });

        stopButton.setEnabled(false);
        stopButton.addActionListener(e -> {

            if(algoritmoActual != null)
                algoritmoActual.stop();

            sb.getLabel().setText("Simulación detenida");

        });

        borrarTodosButton.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> {
                for(Component pc : ListaCuerpos.getComponents()) {
                    if (pc instanceof PanelCuerpo) {
                        ((PanelCuerpo) pc).runDelete();
                    }
                }
                panelCanvas.onChange(List.of());
                panelCanvas.resetVista();
            });
        });

        cargarCSVButton.addActionListener(e -> {
            try {
                JFileChooser chooser = new JFileChooser();
                chooser.addChoosableFileFilter(new FileNameExtensionFilter("CSV", "csv"));

                if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION){
                    for (Cuerpo c : CSVLoader.cargarCuerpos(
                            chooser.getSelectedFile().getAbsolutePath()
                    )) {
                        agregarCuerpo(c);
                    }
                }
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });

        exportarCSVButton.addActionListener((actionEvent) -> {

            JFileChooser chooser = new JFileChooser();
            chooser.addChoosableFileFilter(new FileNameExtensionFilter("Archivos CSV", "csv"));

            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {

                File archivo = chooser.getSelectedFile();

                try {

                    Cuerpo[] cuerpos = _sim.getCuerpos().toArray(new Cuerpo[0]);

                    CSVLoader.exportarCuerpos(
                            archivo.getAbsolutePath(),
                            cuerpos
                    );

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Error al exportar CSV",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                    ex.printStackTrace();
                }
            }
        });
    }

    private void agregarCuerpo(Cuerpo c) {
        if (c.getId() < 0) {
            c.setId(_sim.getCuerpos().size());
        }
        _sim.addCuerpo(c);
        PanelCuerpo pc = new PanelCuerpo(c);
        pc.setOnDelete(() ->
                eliminarCuerpo(c, pc)
        );
        ListaCuerpos.add(pc);
        ListaCuerpos.revalidate();
        ListaCuerpos.repaint();
    }
    private void eliminarCuerpo(Cuerpo c, PanelCuerpo pc) {
        _sim.removeCuerpo(c);
        ListaCuerpos.remove(pc);
        ListaCuerpos.revalidate();
        ListaCuerpos.repaint();
        actualizarSpinnerProcesos();
    }

    private void actualizarSpinnerProcesos() {
        int max = Math.max(1, _sim.getCuerpos().size());
        cantProcesos.setModel(
                new SpinnerNumberModel(1, 1, max, 1)
        );
    }
}

package dev.lordvi.UI.componentes;

import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.entidades.Vector2;
import dev.lordvi.simulador.interfaces.IObserver;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PanelCanvas extends JPanel implements IObserver<List<Cuerpo>> {

    private static final int MAX_ESTELA = 25;
    private static final int MAX_CUERPOS_ESTELA = 300;

    private volatile List<Cuerpo> snapshot = List.of();
    private Rectangle2D vistaFija = null;
    private double zoomFactor = 1.0;
    private final Map<Integer, Deque<Vector2>> estelas = new HashMap<>();

    public PanelCanvas() {
        setBackground(Color.BLACK);
        setDoubleBuffered(true); // evita flickering

        // Permite hacer zoom manual con la rueda del mouse
        addMouseWheelListener(e -> {
            if (e.getWheelRotation() < 0) {
                zoomFactor = Math.min(zoomFactor * 1.15, 20.0);
            } else {
                zoomFactor = Math.max(zoomFactor / 1.15, 0.05);
            }
            repaint();
        });
    }

    public void resetVista() {
        SwingUtilities.invokeLater(() -> {
            vistaFija = null;
            zoomFactor = 1.0;
            estelas.clear();
            repaint();
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        List<Cuerpo> snap = this.snapshot;
        if (snap == null || snap.isEmpty())
            return;

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // Fija la cámara en el primer frame para que el movimiento orbital sea visible
        // y no se "congele" por la auto-escala ante cuerpos que se alejan.
        if (vistaFija == null) {
            vistaFija = calcularBoundingBoxInicial(snap);
        }

        double escala = calcularEscala(vistaFija) * zoomFactor;
        double centroMundoX = vistaFija.getCenterX();
        double centroMundoY = vistaFija.getCenterY();

        dibujarEstelas(g2, snap, centroMundoX, centroMundoY, escala);
        dibujarCuerpos(g2, snap, centroMundoX, centroMundoY, escala);

        g2.dispose();
    }

    /**
     * Calcula una caja cuadrada inicial centrada en el centro de masa (o centro geométrico)
     * con margen de 20%, manteniendo relación de aspecto 1:1.
     */
    private Rectangle2D calcularBoundingBoxInicial(List<Cuerpo> snap) {
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;

        double sumaMasa = 0;
        double cmX = 0;
        double cmY = 0;

        for (Cuerpo c : snap) {
            double x = c.getPosicion().x;
            double y = c.getPosicion().y;
            double m = Math.max(c.getMasa(), 0);

            if (x < minX) minX = x;
            if (y < minY) minY = y;
            if (x > maxX) maxX = x;
            if (y > maxY) maxY = y;

            sumaMasa += m;
            cmX += x * m;
            cmY += y * m;
        }

        double cx = (sumaMasa > 0) ? (cmX / sumaMasa) : (minX + maxX) / 2.0;
        double cy = (sumaMasa > 0) ? (cmY / sumaMasa) : (minY + maxY) / 2.0;

        double maxRadio = 1.0;
        for (Cuerpo c : snap) {
            double dx = Math.abs(c.getPosicion().x - cx);
            double dy = Math.abs(c.getPosicion().y - cy);
            maxRadio = Math.max(maxRadio, Math.max(dx, dy));
        }

        double halfSize = maxRadio * 1.25;
        return new Rectangle2D.Double(
                cx - halfSize,
                cy - halfSize,
                halfSize * 2.0,
                halfSize * 2.0
        );
    }

    private double calcularEscala(Rectangle2D world) {
        double sx = getWidth() / world.getWidth();
        double sy = getHeight() / world.getHeight();
        return Math.min(sx, sy);
    }

    private int mundoAPantallaX(double wx, double centroMundoX, double escala) {
        return (int) Math.round(getWidth() / 2.0 + (wx - centroMundoX) * escala);
    }

    private int mundoAPantallaY(double wy, double centroMundoY, double escala) {
        // Eje Y invertido (arriba positivo en coordenadas matemáticas)
        return (int) Math.round(getHeight() / 2.0 - (wy - centroMundoY) * escala);
    }

    private void dibujarEstelas(Graphics2D g2,
                                List<Cuerpo> snap,
                                double centroMundoX,
                                double centroMundoY,
                                double escala) {
        if (snap.size() > MAX_CUERPOS_ESTELA) {
            return;
        }
        g2.setStroke(new BasicStroke(1.0f));
        for (Cuerpo c : snap) {
            Deque<Vector2> trail = estelas.get(c.getId());
            if (trail == null || trail.size() < 2) continue;

            int idx = 0;
            int total = trail.size();
            Vector2 prev = null;
            for (Vector2 p : trail) {
                if (prev != null) {
                    int alpha = (int) (140.0 * idx / total);
                    g2.setColor(new Color(100, 180, 255, Math.max(15, Math.min(alpha, 160))));
                    int x1 = mundoAPantallaX(prev.x, centroMundoX, escala);
                    int y1 = mundoAPantallaY(prev.y, centroMundoY, escala);
                    int x2 = mundoAPantallaX(p.x, centroMundoX, escala);
                    int y2 = mundoAPantallaY(p.y, centroMundoY, escala);
                    g2.drawLine(x1, y1, x2, y2);
                }
                prev = p;
                idx++;
            }
        }
    }

    private void dibujarCuerpos(Graphics2D g2,
                                List<Cuerpo> snap,
                                double centroMundoX,
                                double centroMundoY,
                                double escala) {
        double maxMasa = 1.0;
        for (Cuerpo c : snap) {
            if (c.getMasa() > maxMasa) {
                maxMasa = c.getMasa();
            }
        }

        for (Cuerpo c : snap) {
            int sx = mundoAPantallaX(c.getPosicion().x, centroMundoX, escala);
            int sy = mundoAPantallaY(c.getPosicion().y, centroMundoY, escala);

            int r = calcularRadioVisual(c, maxMasa);

            g2.setColor(colorPorMasa(c.getMasa(), maxMasa));
            // Diámetro = 2*r centrado en (sx, sy)
            g2.fillOval(sx - r, sy - r, r * 2, r * 2);

            // Vector de velocidad (solo si hay pocos cuerpos para no saturar)
            if (snap.size() <= 150) {
                Vector2 v = c.getVelocidad();
                int vx = (int) (v.x * escala * 15);
                int vy = (int) (v.y * escala * 15);
                g2.setColor(new Color(255, 80, 80, 180));
                g2.drawLine(sx, sy, sx + vx, sy - vy);
            }
        }
    }

    private int calcularRadioVisual(Cuerpo c, double maxMasa) {
        double masa = Math.max(c.getMasa(), 0);
        if (maxMasa <= 1.0) return 3;
        double ratio = Math.log10(masa + 1.0) / Math.log10(maxMasa + 1.0);
        int r = (int) Math.round(2 + ratio * 6);
        return Math.max(2, Math.min(r, 9));
    }

    private Color colorPorMasa(double masa, double maxMasa) {
        if (maxMasa > 0 && masa >= maxMasa * 0.5) {
            return new Color(255, 220, 90); // Cuerpo central masivo (amarillo dorado)
        }
        double logRatio = (maxMasa > 1.0)
                ? Math.min(1.0, Math.log10(Math.max(masa, 1.0)) / Math.log10(maxMasa))
                : 0.5;
        float v = (float) Math.max(0.25, Math.min(1.0, logRatio));
        return new Color(v * 0.7f, Math.min(1.0f, 0.5f + v * 0.5f), 1.0f);
    }

    @Override
    public void onChange(List<Cuerpo> value) {
        this.snapshot = value;
        SwingUtilities.invokeLater(() -> {
            if (value != null && value.size() <= MAX_CUERPOS_ESTELA) {
                for (Cuerpo c : value) {
                    Deque<Vector2> trail = estelas.computeIfAbsent(c.getId(), k -> new ArrayDeque<>(MAX_ESTELA + 1));
                    trail.addLast(c.getPosicion().copy());
                    if (trail.size() > MAX_ESTELA) {
                        trail.removeFirst();
                    }
                }
            }
            repaint();
        });
    }
}
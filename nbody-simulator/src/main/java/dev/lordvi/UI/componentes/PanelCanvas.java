package dev.lordvi.UI.componentes;

import dev.lordvi.simulador.entidades.Cuerpo;
import dev.lordvi.simulador.entidades.Vector2;
import dev.lordvi.simulador.interfaces.IObserver;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.util.List;

public class PanelCanvas extends JPanel implements IObserver<List<Cuerpo>> {

    private List<Cuerpo> snapshot = List.of();

    public PanelCanvas() {
        setBackground(Color.BLACK);
        setDoubleBuffered(true); // evita flickering
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (snapshot == null || snapshot.isEmpty())
            return;

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        Rectangle2D world = calcularBoundingBox();
        if (world == null) return;

        double escala = calcularEscala(world);

        dibujarCuerpos(g2, world, escala);

        g2.dispose();
    }


    // Bounding box estable
    private Rectangle2D calcularBoundingBox() {

        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;

        for (Cuerpo c : snapshot) {

            double x = c.getPosicion().x;
            double y = c.getPosicion().y;

            if (x < minX) minX = x;
            if (y < minY) minY = y;
            if (x > maxX) maxX = x;
            if (y > maxY) maxY = y;
        }

        if (maxX - minX < 1) maxX = minX + 1;
        if (maxY - minY < 1) maxY = minY + 1;

        double padding = Math.max(
                maxX - minX,
                maxY - minY
        ) * 0.15;

        return new Rectangle2D.Double(
                minX - padding,
                minY - padding,
                (maxX - minX) + padding * 2,
                (maxY - minY) + padding * 2
        );
    }


    private double calcularEscala(Rectangle2D world) {

        double sx = getWidth()  / world.getWidth();
        double sy = getHeight() / world.getHeight();

        return Math.min(sx, sy);
    }


    private void dibujarCuerpos(Graphics2D g2,
                                Rectangle2D world,
                                double escala) {

        int panelHeight = getHeight();

        for (Cuerpo c : snapshot) {

            double wx = c.getPosicion().x;
            double wy = c.getPosicion().y;

            int sx = (int) ((wx - world.getX()) * escala);
            int sy = (int) ((wy - world.getY()) * escala);

            // invertir eje Y
            sy = panelHeight - sy;

            int r = calcularRadioVisual(c);

            g2.setColor(colorPorMasa(c.getMasa()));

            g2.fillOval(
                    sx - r,
                    sy - r,
                    r,
                    r
            );

            Vector2 v = c.getVelocidad();

            int vx = (int)(v.x * escala * 5);
            int vy = (int)(v.y * escala * 5);

            g2.setColor(Color.RED);

            g2.drawLine(
                    sx,
                    sy,
                    sx + vx,
                    sy - vy
            );
        }
    }


    // Tamaño visual estable
    private int calcularRadioVisual(Cuerpo c) {

        double masa = c.getMasa();

        int r = (int) (Math.log(masa + 1) * 2.5);

        return Math.max(2, Math.min(r, 12));
    }


    // Color según masa (mucho más visual)
    private Color colorPorMasa(double masa) {

        float v = (float) Math.min(1.0, masa / 100.0f);

        return new Color(
                v,
                v,
                1.0f
        );
    }


    @Override
    public void onChange(List<Cuerpo> value) {

        this.snapshot = value;

        repaint();
    }
}
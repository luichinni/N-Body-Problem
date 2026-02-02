package dev.lordvi.UI.componentes;

import dev.lordvi.simulador.entidades.Cuerpo;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.util.List;

public class PanelCanvas extends JPanel {

    private List<Cuerpo> snapshot = List.of();

    public PanelCanvas() {
        setBackground(Color.BLACK);
    }

    public void setSnapshot(List<Cuerpo> snapshot) {
        System.out.println("PIntando");
        this.snapshot = snapshot;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (snapshot == null || snapshot.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        Rectangle2D world = calcularBoundingBox();
        if (world == null) return;

        double escala = calcularEscala(world);
        dibujarCuerpos(g2, world, escala);
    }

    private Rectangle2D calcularBoundingBox() {
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;

        for (Cuerpo c : snapshot) {
            minX = Math.min(minX, c.getPosicion().x);
            minY = Math.min(minY, c.getPosicion().y);
            maxX = Math.max(maxX, c.getPosicion().x);
            maxY = Math.max(maxY, c.getPosicion().y);
        }

        if (maxX == minX) maxX += 1;
        if (maxY == minY) maxY += 1;

        double padding = Math.max(
                maxX - minX,
                maxY - minY
        ) * 0.1;

        return new Rectangle2D.Double(
                minX - padding, minY - padding,
                (maxX - minX) + padding * 2,
                (maxY - minY) + padding * 2
        );
    }

    private double calcularEscala(Rectangle2D world) {
        double sx = getWidth()  / world.getWidth();
        double sy = getHeight() / world.getHeight();
        return Math.min(sx, sy) * 0.9;
    }

    private void dibujarCuerpos(Graphics2D g2,
                                Rectangle2D world,
                                double escala) {

        for (Cuerpo c : snapshot) {
            int sx = (int) ((c.getPosicion().x - world.getX()) * escala);
            int sy = (int) ((c.getPosicion().y - world.getY()) * escala);

            sy = getHeight() - sy;

            int r = Math.max(3, (int) Math.log(c.getMasa() + 1) * 3);
            r= 1;

            g2.setColor(Color.WHITE);
            g2.fillOval(sx - r, sy - r, r * 2, r * 2);
        }
    }
}


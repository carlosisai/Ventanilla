
package com.mycompany.maingrafo;
import java.awt.*;
import java.util.List;
import javax.swing.JPanel;

class PanelMapa extends JPanel {
    private final Grafo grafo;
    private List<Nodo> camino = List.of();

    PanelMapa(Grafo grafo) {
        this.grafo = grafo;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(480, 420));
    }

    void resaltar(List<Nodo> nuevo) {
        camino = nuevo;
        repaint();
    }

    private Point punto(int i) {
        double ang = 2 * Math.PI * i / grafo.tamano() - Math.PI / 2;
        return new Point((int) (getWidth() / 2.0 + Math.cos(ang) * (getWidth() / 2.0 - 70)),
                (int) (getHeight() / 2.0 + Math.sin(ang) * (getHeight() / 2.0 - 40)));
    }

    private boolean enCamino(Nodo a, Nodo b) {
        for (int i = 0; i + 1 < camino.size(); i++)
            if ((camino.get(i) == a && camino.get(i + 1) == b) || (camino.get(i) == b && camino.get(i + 1) == a))
                return true;
        return false;
    }

    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Nodo n : grafo.getNodos()) {
            for (Enlace e = n.getPrimerEnlace(); e != null; e = e.getSiguiente()) {
                if (n.getIndice() > e.getDestino().getIndice()) continue;
                boolean activo = enCamino(n, e.getDestino());
                g.setColor(activo ? new Color(220, 80, 30) : new Color(190, 190, 190));
                g.setStroke(new BasicStroke(activo ? 4 : 1));
                Point a = punto(n.getIndice()), b = punto(e.getDestino().getIndice());
                g.drawLine(a.x, a.y, b.x, b.y);
            }
        }
        for (Nodo n : grafo.getNodos()) {
            Point p = punto(n.getIndice());
            g.setColor(new Color(30, 90, 160));
            g.fillOval(p.x - 8, p.y - 8, 16, 16);
            g.setColor(Color.BLACK);
            g.drawString(n.getNombre(), p.x - g.getFontMetrics().stringWidth(n.getNombre()) / 2, p.y - 12);
        }
    }
}
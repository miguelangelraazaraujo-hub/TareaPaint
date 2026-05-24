package paint.vista;

import paint.figuras.Figura;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

public class LienzoPanel extends JPanel {

    private List<Figura> figuras = new ArrayList<>();
    private List<Point> verticesIrregular = new ArrayList<>();
    private int previewX, previewY;
    private boolean showPreview = false;

    public LienzoPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(700, 520));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (Figura f : figuras) {
            f.dibujar(g2d);
        }

        // Draw in-progress irregular polygon
        if (!verticesIrregular.isEmpty()) {
            g2d.setColor(Color.GRAY);
            // Existing confirmed segments
            for (int i = 0; i < verticesIrregular.size() - 1; i++) {
                Point p1 = verticesIrregular.get(i);
                Point p2 = verticesIrregular.get(i + 1);
                g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
            }
            // Dashed line to current mouse position
            if (showPreview) {
                Point last = verticesIrregular.get(verticesIrregular.size() - 1);
                g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
                g2d.drawLine(last.x, last.y, previewX, previewY);
                g2d.setStroke(new BasicStroke(1));
            }
            // Draw vertex dots
            g2d.setColor(Color.DARK_GRAY);
            for (Point p : verticesIrregular) {
                g2d.fillOval(p.x - 3, p.y - 3, 6, 6);
            }
        }
    }

    public void addFigura(Figura f) {
        figuras.add(f);
        repaint();
    }

    public List<Figura> getFiguras() { return figuras; }

    public void setFiguras(List<Figura> figuras) {
        this.figuras = new ArrayList<>(figuras);
        repaint();
    }

    public void limpiar() {
        figuras.clear();
        clearPreview();
    }

    public void setPreviewPos(int x, int y) {
        previewX = x;
        previewY = y;
        showPreview = true;
        repaint();
    }

    public void setVerticesIrregular(List<Point> vertices) {
        this.verticesIrregular = vertices;
        repaint();
    }

    public void clearPreview() {
        showPreview = false;
        verticesIrregular.clear();
        repaint();
    }
}

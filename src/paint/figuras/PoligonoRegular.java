package paint.figuras;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.List;

public class PoligonoRegular extends Figura {

    private final int cx, cy, radio, numLados;
    private final double anguloInicial;

    public PoligonoRegular(int cx, int cy, int radio, int numLados, double anguloInicial,
                           Color colorLinea, Color colorRelleno, boolean conRelleno) {
        super(colorLinea, colorRelleno, conRelleno);
        this.cx = cx; this.cy = cy;
        this.radio = radio;
        this.numLados = numLados;
        this.anguloInicial = anguloInicial;
    }

    private Polygon buildPolygon() {
        int[] xs = new int[numLados];
        int[] ys = new int[numLados];
        for (int i = 0; i < numLados; i++) {
            double a = anguloInicial + i * (2 * Math.PI / numLados);
            xs[i] = (int) Math.round(cx + radio * Math.cos(a));
            ys[i] = (int) Math.round(cy + radio * Math.sin(a));
        }
        return new Polygon(xs, ys, numLados);
    }

    @Override
    public void dibujar(Graphics2D g2d) {
        Polygon poly = buildPolygon();
        if (conRelleno) {
            g2d.setColor(colorRelleno);
            g2d.fillPolygon(poly);
        }
        g2d.setColor(colorLinea);
        g2d.drawPolygon(poly);
    }

    @Override
    public String getTipo() { return "POLIGONO_REGULAR"; }

    @Override
    public int getNumLados() { return numLados; }

    @Override
    public double getRadio() { return radio; }

    @Override
    public double getAnguloInicial() { return anguloInicial; }

    @Override
    public List<int[]> getPuntosDB() {
        return List.of(new int[]{0, cx, cy});
    }

    public int getCx() { return cx; }
    public int getCy() { return cy; }
    public int getRadioInt() { return radio; }
}

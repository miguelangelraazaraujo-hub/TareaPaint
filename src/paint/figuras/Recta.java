package paint.figuras;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

public class Recta extends Figura {

    private final int x1, y1, x2, y2;

    public Recta(int x1, int y1, int x2, int y2, Color colorLinea) {
        super(colorLinea, Color.BLACK, false);
        this.x1 = x1; this.y1 = y1;
        this.x2 = x2; this.y2 = y2;
    }

    @Override
    public void dibujar(Graphics2D g2d) {
        g2d.setColor(colorLinea);
        g2d.drawLine(x1, y1, x2, y2);
    }

    @Override
    public String getTipo() { return "RECTA"; }

    @Override
    public List<int[]> getPuntosDB() {
        return List.of(new int[]{0, x1, y1}, new int[]{1, x2, y2});
    }

    public int getX1() { return x1; }
    public int getY1() { return y1; }
    public int getX2() { return x2; }
    public int getY2() { return y2; }
}

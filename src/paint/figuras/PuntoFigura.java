package paint.figuras;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

public class PuntoFigura extends Figura {

    private final int x, y;

    public PuntoFigura(int x, int y, Color colorLinea) {
        super(colorLinea, Color.BLACK, false);
        this.x = x;
        this.y = y;
    }

    @Override
    public void dibujar(Graphics2D g2d) {
        g2d.setColor(colorLinea);
        g2d.fillOval(x - 3, y - 3, 6, 6);
    }

    @Override
    public String getTipo() { return "PUNTO"; }

    @Override
    public List<int[]> getPuntosDB() {
        return List.of(new int[]{0, x, y});
    }

    public int getX() { return x; }
    public int getY() { return y; }
}

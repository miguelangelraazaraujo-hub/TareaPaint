package paint.figuras;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

public class Circunferencia extends Figura {

    private final int cx, cy, radio;

    public Circunferencia(int cx, int cy, int radio,
                          Color colorLinea, Color colorRelleno, boolean conRelleno) {
        super(colorLinea, colorRelleno, conRelleno);
        this.cx = cx; this.cy = cy; this.radio = radio;
    }

    @Override
    public void dibujar(Graphics2D g2d) {
        int x = cx - radio, y = cy - radio, d = radio * 2;
        if (conRelleno) {
            g2d.setColor(colorRelleno);
            g2d.fillOval(x, y, d, d);
        }
        g2d.setColor(colorLinea);
        g2d.drawOval(x, y, d, d);
    }

    @Override
    public String getTipo() { return "CIRCUNFERENCIA"; }

    @Override
    public double getRadio() { return radio; }

    @Override
    public List<int[]> getPuntosDB() {
        return List.of(new int[]{0, cx, cy});
    }

    public int getCx() { return cx; }
    public int getCy() { return cy; }
    public int getRadioInt() { return radio; }
}

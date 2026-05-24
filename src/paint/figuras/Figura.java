package paint.figuras;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

public abstract class Figura {

    protected int id;
    protected Color colorLinea;
    protected Color colorRelleno;
    protected boolean conRelleno;
    protected int ordenZ;

    protected Figura(Color colorLinea, Color colorRelleno, boolean conRelleno) {
        this.colorLinea = colorLinea;
        this.colorRelleno = colorRelleno;
        this.conRelleno = conRelleno;
    }

    public abstract void dibujar(Graphics2D g2d);

    public abstract String getTipo();

    /** Returns list of {orden, x, y} rows for DB storage. */
    public abstract List<int[]> getPuntosDB();

    public int getNumLados() { return 0; }
    public double getRadio() { return 0; }
    public double getAnguloInicial() { return 0; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Color getColorLinea() { return colorLinea; }
    public Color getColorRelleno() { return colorRelleno; }
    public boolean isConRelleno() { return conRelleno; }
    public int getOrdenZ() { return ordenZ; }
    public void setOrdenZ(int ordenZ) { this.ordenZ = ordenZ; }
}

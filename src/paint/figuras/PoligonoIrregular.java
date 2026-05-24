package paint.figuras;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.util.ArrayList;
import java.util.List;

public class PoligonoIrregular extends Figura {

    private final List<Point> vertices;

    public PoligonoIrregular(List<Point> vertices,
                             Color colorLinea, Color colorRelleno, boolean conRelleno) {
        super(colorLinea, colorRelleno, conRelleno);
        this.vertices = new ArrayList<>(vertices);
    }

    @Override
    public void dibujar(Graphics2D g2d) {
        if (vertices.size() < 2) return;
        int n = vertices.size();
        int[] xs = vertices.stream().mapToInt(p -> p.x).toArray();
        int[] ys = vertices.stream().mapToInt(p -> p.y).toArray();
        Polygon poly = new Polygon(xs, ys, n);
        if (conRelleno && n >= 3) {
            g2d.setColor(colorRelleno);
            g2d.fillPolygon(poly);
        }
        g2d.setColor(colorLinea);
        g2d.drawPolygon(poly);
    }

    /**
     * Returns true if adding nuevoVertice to verticesActuales would create
     * an intersection with any non-adjacent existing segment.
     */
    public static boolean seCruza(List<Point> verticesActuales, Point nuevoVertice) {
        int n = verticesActuales.size();
        if (n < 2) return false;
        Point p1 = verticesActuales.get(n - 1);
        Point p2 = nuevoVertice;
        // Check against all segments except the one sharing endpoint p1
        for (int i = 0; i < n - 2; i++) {
            if (segmentosSeCortan(p1, p2, verticesActuales.get(i), verticesActuales.get(i + 1))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns true if the closing segment (last vertex → first vertex) would
     * intersect any non-adjacent segment.
     */
    public static boolean seCruzaAlCerrar(List<Point> vertices) {
        int n = vertices.size();
        if (n < 3) return false;
        Point p1 = vertices.get(n - 1);
        Point p2 = vertices.get(0);
        // Skip first (shares p2) and last (shares p1) segments
        for (int i = 1; i < n - 2; i++) {
            if (segmentosSeCortan(p1, p2, vertices.get(i), vertices.get(i + 1))) {
                return true;
            }
        }
        return false;
    }

    private static boolean segmentosSeCortan(Point p1, Point p2, Point q1, Point q2) {
        double d1 = direccion(q1, q2, p1);
        double d2 = direccion(q1, q2, p2);
        double d3 = direccion(p1, p2, q1);
        double d4 = direccion(p1, p2, q2);
        return ((d1 > 0 && d2 < 0) || (d1 < 0 && d2 > 0))
            && ((d3 > 0 && d4 < 0) || (d3 < 0 && d4 > 0));
    }

    private static double direccion(Point pi, Point pj, Point pk) {
        return (double)(pk.x - pi.x) * (pj.y - pi.y)
             - (double)(pj.x - pi.x) * (pk.y - pi.y);
    }

    @Override
    public String getTipo() { return "POLIGONO_IRREGULAR"; }

    @Override
    public List<int[]> getPuntosDB() {
        List<int[]> pts = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i++) {
            pts.add(new int[]{i, vertices.get(i).x, vertices.get(i).y});
        }
        return pts;
    }

    public List<Point> getVertices() { return vertices; }
}

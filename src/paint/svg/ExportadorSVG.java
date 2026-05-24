package paint.svg;

import paint.figuras.*;

import java.awt.Color;
import java.awt.Point;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class ExportadorSVG {

    public static void exportar(List<Figura> figuras, String ruta,
                                int ancho, int alto) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append(String.format(
            "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%d\" height=\"%d\" " +
            "style=\"background:white\">\n", ancho, alto));
        for (Figura f : figuras) {
            sb.append(toSVG(f)).append("\n");
        }
        sb.append("</svg>\n");
        try (PrintWriter pw = new PrintWriter(new FileWriter(ruta))) {
            pw.print(sb);
        }
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static String toSVG(Figura f) {
        String stroke = hex(f.getColorLinea());
        String fill   = f.isConRelleno() ? hex(f.getColorRelleno()) : "none";

        return switch (f.getTipo()) {
            case "PUNTO" -> {
                PuntoFigura p = (PuntoFigura) f;
                yield String.format(
                    "  <circle cx=\"%d\" cy=\"%d\" r=\"3\" fill=\"%s\"/>",
                    p.getX(), p.getY(), stroke);
            }
            case "RECTA" -> {
                Recta r = (Recta) f;
                yield String.format(
                    "  <line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" " +
                    "stroke=\"%s\" stroke-width=\"1\"/>",
                    r.getX1(), r.getY1(), r.getX2(), r.getY2(), stroke);
            }
            case "CIRCUNFERENCIA" -> {
                Circunferencia c = (Circunferencia) f;
                yield String.format(
                    "  <circle cx=\"%d\" cy=\"%d\" r=\"%d\" stroke=\"%s\" " +
                    "fill=\"%s\" stroke-width=\"1\"/>",
                    c.getCx(), c.getCy(), c.getRadioInt(), stroke, fill);
            }
            case "POLIGONO_REGULAR" -> {
                PoligonoRegular pr = (PoligonoRegular) f;
                StringBuilder pts = new StringBuilder();
                int n = pr.getNumLados();
                double ang = pr.getAnguloInicial();
                for (int i = 0; i < n; i++) {
                    double a = ang + i * (2 * Math.PI / n);
                    int px = (int) Math.round(pr.getCx() + pr.getRadioInt() * Math.cos(a));
                    int py = (int) Math.round(pr.getCy() + pr.getRadioInt() * Math.sin(a));
                    if (i > 0) pts.append(" ");
                    pts.append(px).append(",").append(py);
                }
                yield String.format(
                    "  <polygon points=\"%s\" stroke=\"%s\" fill=\"%s\" stroke-width=\"1\"/>",
                    pts, stroke, fill);
            }
            case "POLIGONO_IRREGULAR" -> {
                PoligonoIrregular pi = (PoligonoIrregular) f;
                StringBuilder pts = new StringBuilder();
                List<Point> verts = pi.getVertices();
                for (int i = 0; i < verts.size(); i++) {
                    if (i > 0) pts.append(" ");
                    pts.append(verts.get(i).x).append(",").append(verts.get(i).y);
                }
                yield String.format(
                    "  <polygon points=\"%s\" stroke=\"%s\" fill=\"%s\" stroke-width=\"1\"/>",
                    pts, stroke, fill);
            }
            default -> "";
        };
    }
}

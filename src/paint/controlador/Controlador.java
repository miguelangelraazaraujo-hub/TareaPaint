package paint.controlador;

import paint.figuras.*;
import paint.modelo.Modelo;
import paint.svg.ExportadorSVG;
import paint.vista.LienzoPanel;
import paint.vista.VistaMain;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class Controlador implements MouseListener, MouseMotionListener {

    private final VistaMain vista;
    private final Modelo modelo;

    // Two-click drawing state
    private int click1X, click1Y;
    private boolean esperandoSegundoClick = false;

    // Irregular polygon state
    private List<Point> verticesIrregular = new ArrayList<>();

    public Controlador(VistaMain vista, Modelo modelo) {
        this.vista  = vista;
        this.modelo = modelo;
        try {
            modelo.inicializarBD();
            recargarLista();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Error al conectar con la BD:\n" + e.getMessage(),
                "Error BD", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --------------------------------------------------------- mouse events

    @Override
    public void mouseClicked(MouseEvent e) {
        int x = e.getX(), y = e.getY();
        String tool   = vista.getHerramientaSeleccionada();
        Color cLinea  = vista.getColorLinea();
        Color cRelleno= vista.getColorRelleno();
        boolean relleno = vista.isConRelleno();
        LienzoPanel lienzo = vista.getLienzo();

        switch (tool) {
            case "Punto" ->
                lienzo.addFigura(new PuntoFigura(x, y, cLinea));

            case "Recta" -> {
                if (!esperandoSegundoClick) {
                    click1X = x; click1Y = y;
                    esperandoSegundoClick = true;
                } else {
                    lienzo.addFigura(new Recta(click1X, click1Y, x, y, cLinea));
                    esperandoSegundoClick = false;
                    lienzo.clearPreview();
                }
            }

            case "Circunferencia" -> {
                if (!esperandoSegundoClick) {
                    click1X = x; click1Y = y;
                    esperandoSegundoClick = true;
                } else {
                    int r = (int) Math.round(dist(click1X, click1Y, x, y));
                    lienzo.addFigura(new Circunferencia(click1X, click1Y, r,
                                                        cLinea, cRelleno, relleno));
                    esperandoSegundoClick = false;
                    lienzo.clearPreview();
                }
            }

            case "Polígono Regular" -> {
                if (!esperandoSegundoClick) {
                    click1X = x; click1Y = y;
                    esperandoSegundoClick = true;
                } else {
                    int r      = (int) Math.round(dist(click1X, click1Y, x, y));
                    double ang = Math.atan2(y - click1Y, x - click1X);
                    int lados  = vista.getNumLados();
                    lienzo.addFigura(new PoligonoRegular(click1X, click1Y, r,
                                                          lados, ang,
                                                          cLinea, cRelleno, relleno));
                    esperandoSegundoClick = false;
                    lienzo.clearPreview();
                }
            }

            case "Polígono Irregular" -> {
                if (e.getButton() == MouseEvent.BUTTON3) {
                    // Right-click: close polygon
                    if (verticesIrregular.size() >= 3) {
                        if (PoligonoIrregular.seCruzaAlCerrar(verticesIrregular)) {
                            JOptionPane.showMessageDialog(vista,
                                "El polígono cerrado cruzaría sus lados.",
                                "Advertencia", JOptionPane.WARNING_MESSAGE);
                        } else {
                            lienzo.addFigura(new PoligonoIrregular(
                                new ArrayList<>(verticesIrregular),
                                cLinea, cRelleno, relleno));
                            verticesIrregular.clear();
                            lienzo.clearPreview();
                        }
                    } else {
                        JOptionPane.showMessageDialog(vista,
                            "Se necesitan al menos 3 vértices para cerrar el polígono.",
                            "Aviso", JOptionPane.INFORMATION_MESSAGE);
                    }
                } else {
                    // Left-click: add vertex
                    Point nuevo = new Point(x, y);
                    if (PoligonoIrregular.seCruza(verticesIrregular, nuevo)) {
                        JOptionPane.showMessageDialog(vista,
                            "Ese vértice crearía un cruce de lados.",
                            "Advertencia", JOptionPane.WARNING_MESSAGE);
                    } else {
                        verticesIrregular.add(nuevo);
                        lienzo.setVerticesIrregular(new ArrayList<>(verticesIrregular));
                    }
                }
            }
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        if (esperandoSegundoClick || !verticesIrregular.isEmpty()) {
            vista.getLienzo().setPreviewPos(e.getX(), e.getY());
        }
    }

    // --------------------------------------------------------- actions

    public void cancelarOperacion() {
        esperandoSegundoClick = false;
        verticesIrregular.clear();
        vista.getLienzo().clearPreview();
    }

    public void guardarDibujo(String nombre) {
        if (nombre.isBlank()) {
            JOptionPane.showMessageDialog(vista,
                "Introduce un nombre para el dibujo.", "Aviso",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<Figura> figuras = vista.getLienzo().getFiguras();
        if (figuras.isEmpty()) {
            JOptionPane.showMessageDialog(vista,
                "El lienzo está vacío.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            modelo.guardarDibujo(nombre, figuras);
            recargarLista();
            JOptionPane.showMessageDialog(vista,
                "Dibujo guardado.", "OK", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            error("Error al guardar", ex);
        }
    }

    public void cargarDibujo(int id) {
        try {
            List<Figura> figuras = modelo.cargarDibujo(id);
            vista.getLienzo().setFiguras(figuras);
            cancelarOperacion();
        } catch (SQLException ex) {
            error("Error al cargar", ex);
        }
    }

    public void borrarDibujo(int id) {
        int ok = JOptionPane.showConfirmDialog(vista,
            "¿Borrar el dibujo seleccionado?", "Confirmar",
            JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                modelo.borrarDibujo(id);
                recargarLista();
            } catch (SQLException ex) {
                error("Error al borrar", ex);
            }
        }
    }

    public void exportarSVG(int id) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("dibujo.svg"));
        if (fc.showSaveDialog(vista) == JFileChooser.APPROVE_OPTION) {
            String ruta = fc.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".svg")) ruta += ".svg";
            try {
                List<Figura> figuras = modelo.cargarDibujo(id);
                ExportadorSVG.exportar(figuras, ruta,
                    vista.getLienzo().getWidth(),
                    vista.getLienzo().getHeight());
                JOptionPane.showMessageDialog(vista,
                    "SVG exportado:\n" + ruta, "OK",
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                error("Error al exportar SVG", ex);
            }
        }
    }

    // --------------------------------------------------------- helpers

    private void recargarLista() throws SQLException {
        vista.actualizarListaDibujos(modelo.obtenerDibujos());
    }

    private void error(String msg, Exception ex) {
        JOptionPane.showMessageDialog(vista,
            msg + ":\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static double dist(int x1, int y1, int x2, int y2) {
        return Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
    }

    // Unused mouse events
    @Override public void mousePressed(MouseEvent e)  {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e)  {}
    @Override public void mouseExited(MouseEvent e)   {}
    @Override public void mouseDragged(MouseEvent e)  {}
}

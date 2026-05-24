package paint.modelo;

import paint.figuras.*;

import java.awt.Color;
import java.awt.Point;
import java.sql.*;
import java.util.*;

public class Modelo {

    private static final String URL_BASE = "jdbc:mariadb://localhost:3306/";
    private static final String URL_DB   = "jdbc:mariadb://localhost:3306/Paint";
    private static final String USER     = "root";
    private static final String PASSWORD = "entrada";

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL_DB, USER, PASSWORD);
    }

    // ------------------------------------------------------------------ init

    public void inicializarBD() throws SQLException {
        try (Connection c = DriverManager.getConnection(URL_BASE, USER, PASSWORD);
             Statement st = c.createStatement()) {
            st.executeUpdate(
                "CREATE DATABASE IF NOT EXISTS Paint " +
                "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
            );
        }
        try (Connection c = conectar(); Statement st = c.createStatement()) {
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS dibujos (" +
                "  id     INT AUTO_INCREMENT PRIMARY KEY," +
                "  nombre VARCHAR(100) NOT NULL," +
                "  fecha  TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS figuras (" +
                "  id            INT AUTO_INCREMENT PRIMARY KEY," +
                "  dibujo_id     INT NOT NULL," +
                "  tipo          VARCHAR(30) NOT NULL," +
                "  orden_z       INT NOT NULL," +
                "  color_linea   INT NOT NULL," +
                "  color_relleno INT NOT NULL," +
                "  con_relleno   BOOLEAN NOT NULL DEFAULT FALSE," +
                "  num_lados     INT    DEFAULT 0," +
                "  radio         DOUBLE DEFAULT 0," +
                "  angulo_inicial DOUBLE DEFAULT 0," +
                "  FOREIGN KEY (dibujo_id) REFERENCES dibujos(id) ON DELETE CASCADE" +
                ")"
            );
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS puntos (" +
                "  id        INT AUTO_INCREMENT PRIMARY KEY," +
                "  figura_id INT NOT NULL," +
                "  orden     INT NOT NULL," +
                "  x         INT NOT NULL," +
                "  y         INT NOT NULL," +
                "  FOREIGN KEY (figura_id) REFERENCES figuras(id) ON DELETE CASCADE" +
                ")"
            );
        }
    }

    // ----------------------------------------------------------------- CRUD

    public List<String[]> obtenerDibujos() throws SQLException {
        List<String[]> lista = new ArrayList<>();
        try (Connection c = conectar();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT id, nombre, fecha FROM dibujos ORDER BY fecha DESC")) {
            while (rs.next()) {
                lista.add(new String[]{
                    String.valueOf(rs.getInt("id")),
                    rs.getString("nombre"),
                    rs.getString("fecha")
                });
            }
        }
        return lista;
    }

    public int guardarDibujo(String nombre, List<Figura> figuras) throws SQLException {
        try (Connection c = conectar()) {
            c.setAutoCommit(false);
            try {
                int dibujoId;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO dibujos (nombre) VALUES (?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nombre);
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) {
                        k.next();
                        dibujoId = k.getInt(1);
                    }
                }
                for (int i = 0; i < figuras.size(); i++) {
                    Figura f = figuras.get(i);
                    int figId;
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO figuras " +
                            "(dibujo_id,tipo,orden_z,color_linea,color_relleno," +
                            " con_relleno,num_lados,radio,angulo_inicial) " +
                            "VALUES (?,?,?,?,?,?,?,?,?)",
                            Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, dibujoId);
                        ps.setString(2, f.getTipo());
                        ps.setInt(3, i);
                        ps.setInt(4, f.getColorLinea().getRGB());
                        ps.setInt(5, f.getColorRelleno().getRGB());
                        ps.setBoolean(6, f.isConRelleno());
                        ps.setInt(7, f.getNumLados());
                        ps.setDouble(8, f.getRadio());
                        ps.setDouble(9, f.getAnguloInicial());
                        ps.executeUpdate();
                        try (ResultSet k = ps.getGeneratedKeys()) {
                            k.next();
                            figId = k.getInt(1);
                        }
                    }
                    for (int[] pt : f.getPuntosDB()) {
                        try (PreparedStatement ps = c.prepareStatement(
                                "INSERT INTO puntos (figura_id,orden,x,y) VALUES (?,?,?,?)")) {
                            ps.setInt(1, figId);
                            ps.setInt(2, pt[0]);
                            ps.setInt(3, pt[1]);
                            ps.setInt(4, pt[2]);
                            ps.executeUpdate();
                        }
                    }
                }
                c.commit();
                return dibujoId;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Figura> cargarDibujo(int dibujoId) throws SQLException {
        List<Figura> figuras = new ArrayList<>();
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT * FROM figuras WHERE dibujo_id = ? ORDER BY orden_z")) {
            ps.setInt(1, dibujoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int figId       = rs.getInt("id");
                    String tipo     = rs.getString("tipo");
                    Color cLinea    = new Color(rs.getInt("color_linea"), true);
                    Color cRelleno  = new Color(rs.getInt("color_relleno"), true);
                    boolean relleno = rs.getBoolean("con_relleno");
                    int numLados    = rs.getInt("num_lados");
                    int radio       = (int) rs.getDouble("radio");
                    double angulo   = rs.getDouble("angulo_inicial");

                    List<int[]> pts = new ArrayList<>();
                    try (PreparedStatement ps2 = c.prepareStatement(
                            "SELECT x,y FROM puntos WHERE figura_id=? ORDER BY orden")) {
                        ps2.setInt(1, figId);
                        try (ResultSet rs2 = ps2.executeQuery()) {
                            while (rs2.next()) {
                                pts.add(new int[]{rs2.getInt("x"), rs2.getInt("y")});
                            }
                        }
                    }

                    Figura fig = switch (tipo) {
                        case "PUNTO" ->
                            new PuntoFigura(pts.get(0)[0], pts.get(0)[1], cLinea);
                        case "RECTA" ->
                            new Recta(pts.get(0)[0], pts.get(0)[1],
                                      pts.get(1)[0], pts.get(1)[1], cLinea);
                        case "CIRCUNFERENCIA" ->
                            new Circunferencia(pts.get(0)[0], pts.get(0)[1],
                                               radio, cLinea, cRelleno, relleno);
                        case "POLIGONO_REGULAR" ->
                            new PoligonoRegular(pts.get(0)[0], pts.get(0)[1],
                                                radio, numLados, angulo,
                                                cLinea, cRelleno, relleno);
                        case "POLIGONO_IRREGULAR" -> {
                            List<Point> verts = new ArrayList<>();
                            for (int[] p : pts) verts.add(new Point(p[0], p[1]));
                            yield new PoligonoIrregular(verts, cLinea, cRelleno, relleno);
                        }
                        default -> null;
                    };
                    if (fig != null) {
                        fig.setId(figId);
                        figuras.add(fig);
                    }
                }
            }
        }
        return figuras;
    }

    public void borrarDibujo(int dibujoId) throws SQLException {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM dibujos WHERE id = ?")) {
            ps.setInt(1, dibujoId);
            ps.executeUpdate();
        }
    }
}

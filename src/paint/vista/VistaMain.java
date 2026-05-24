package paint.vista;

import paint.controlador.Controlador;
import paint.modelo.Modelo;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

public class VistaMain extends JFrame {

    // Left panel controls
    private JComboBox<String> comboHerramienta;
    private JSlider sliderLados;
    private JLabel lblLados;
    private JButton btnColorLinea, btnColorRelleno;
    private JCheckBox chkRelleno;
    private JTextField txtNombreDibujo;
    private JButton btnGuardar, btnLimpiar, btnNuevo;

    // Right panel controls
    private JList<String> listaDibujos;
    private DefaultListModel<String> modeloLista;
    private JButton btnCargar, btnBorrar, btnExportarSVG;

    // Canvas
    private LienzoPanel lienzo;

    // State
    private Color colorLinea   = Color.BLACK;
    private Color colorRelleno = Color.WHITE;
    private List<String[]> dibujosDB = new ArrayList<>();
    private Controlador controlador;

    public VistaMain() {
        setTitle("Paint MVC — Dibujo con BD");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(4, 4));
        initComponents();
        initControlador();
        pack();
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(950, 620));
    }

    // ---------------------------------------------------------------- UI init

    private void initComponents() {
        add(buildPanelIzquierdo(), BorderLayout.WEST);
        add(buildPanelLienzo(),   BorderLayout.CENTER);
        add(buildPanelDerecho(),  BorderLayout.EAST);
    }

    private JPanel buildPanelIzquierdo() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(8, 8, 8, 4));
        p.setPreferredSize(new Dimension(195, 0));

        // --- Figura selector ---
        p.add(titulo("Figura"));
        String[] figuras = {"Punto", "Recta", "Circunferencia",
                            "Polígono Regular", "Polígono Irregular"};
        comboHerramienta = new JComboBox<>(figuras);
        fill(comboHerramienta, 28);
        p.add(comboHerramienta);
        p.add(Box.createVerticalStrut(8));

        // --- Slider lados (solo para polígono regular) ---
        lblLados = new JLabel("Lados: 5");
        lblLados.setAlignmentX(LEFT_ALIGNMENT);
        p.add(lblLados);
        sliderLados = new JSlider(3, 20, 5);
        sliderLados.setMajorTickSpacing(5);
        sliderLados.setMinorTickSpacing(1);
        sliderLados.setPaintTicks(true);
        sliderLados.setPaintLabels(true);
        sliderLados.setAlignmentX(LEFT_ALIGNMENT);
        sliderLados.setEnabled(false);
        lblLados.setEnabled(false);
        sliderLados.addChangeListener(e -> lblLados.setText("Lados: " + sliderLados.getValue()));
        p.add(sliderLados);
        p.add(Box.createVerticalStrut(10));

        // --- Colores ---
        p.add(titulo("Colores"));
        btnColorLinea = colorBtn("Color línea", colorLinea);
        btnColorLinea.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Color de línea", colorLinea);
            if (c != null) { colorLinea = c; btnColorLinea.setBackground(c); }
        });
        fill(btnColorLinea, 28);
        p.add(btnColorLinea);
        p.add(Box.createVerticalStrut(4));

        btnColorRelleno = colorBtn("Color relleno", colorRelleno);
        btnColorRelleno.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Color de relleno", colorRelleno);
            if (c != null) { colorRelleno = c; btnColorRelleno.setBackground(c); }
        });
        fill(btnColorRelleno, 28);
        p.add(btnColorRelleno);
        p.add(Box.createVerticalStrut(4));

        chkRelleno = new JCheckBox("Con relleno");
        chkRelleno.setAlignmentX(LEFT_ALIGNMENT);
        p.add(chkRelleno);
        p.add(Box.createVerticalStrut(10));

        // --- Acciones sobre lienzo ---
        p.add(titulo("Lienzo"));
        btnNuevo = btn("Nuevo dibujo");
        fill(btnNuevo, 28);
        p.add(btnNuevo);
        p.add(Box.createVerticalStrut(4));
        btnLimpiar = btn("Limpiar lienzo");
        fill(btnLimpiar, 28);
        p.add(btnLimpiar);
        p.add(Box.createVerticalStrut(10));

        // --- Guardar ---
        p.add(titulo("Guardar en BD"));
        txtNombreDibujo = new JTextField("Mi dibujo");
        fill(txtNombreDibujo, 26);
        p.add(txtNombreDibujo);
        p.add(Box.createVerticalStrut(4));
        btnGuardar = btn("Guardar");
        fill(btnGuardar, 28);
        p.add(btnGuardar);

        p.add(Box.createVerticalGlue());
        return p;
    }

    private JScrollPane buildPanelLienzo() {
        lienzo = new LienzoPanel();
        JScrollPane sp = new JScrollPane(lienzo);
        sp.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        return sp;
    }

    private JPanel buildPanelDerecho() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(new EmptyBorder(8, 4, 8, 8));
        p.setPreferredSize(new Dimension(210, 0));

        JLabel lbl = new JLabel("Dibujos en BD");
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
        p.add(lbl, BorderLayout.NORTH);

        modeloLista = new DefaultListModel<>();
        listaDibujos = new JList<>(modeloLista);
        listaDibujos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(listaDibujos), BorderLayout.CENTER);

        JPanel btns = new JPanel(new GridLayout(3, 1, 4, 4));
        btnCargar      = btn("Cargar");
        btnBorrar      = btn("Borrar");
        btnExportarSVG = btn("Exportar SVG");
        btns.add(btnCargar);
        btns.add(btnBorrar);
        btns.add(btnExportarSVG);
        p.add(btns, BorderLayout.SOUTH);
        return p;
    }

    // --------------------------------------------------------- controller init

    private void initControlador() {
        controlador = new Controlador(this, new Modelo());
        lienzo.addMouseListener(controlador);
        lienzo.addMouseMotionListener(controlador);

        // Cancel any in-progress drawing when the tool changes
        comboHerramienta.addActionListener(e -> {
            boolean esRegular = "Polígono Regular".equals(comboHerramienta.getSelectedItem());
            sliderLados.setEnabled(esRegular);
            lblLados.setEnabled(esRegular);
            controlador.cancelarOperacion();
        });

        btnNuevo.addActionListener(e -> {
            lienzo.limpiar();
            txtNombreDibujo.setText("Mi dibujo");
        });
        btnLimpiar.addActionListener(e -> lienzo.limpiar());
        btnGuardar.addActionListener(e ->
            controlador.guardarDibujo(txtNombreDibujo.getText().trim()));

        btnCargar.addActionListener(e -> {
            int idx = listaDibujos.getSelectedIndex();
            if (idx >= 0) controlador.cargarDibujo(Integer.parseInt(dibujosDB.get(idx)[0]));
        });
        btnBorrar.addActionListener(e -> {
            int idx = listaDibujos.getSelectedIndex();
            if (idx >= 0) controlador.borrarDibujo(Integer.parseInt(dibujosDB.get(idx)[0]));
        });
        btnExportarSVG.addActionListener(e -> {
            int idx = listaDibujos.getSelectedIndex();
            if (idx >= 0) {
                controlador.exportarSVG(Integer.parseInt(dibujosDB.get(idx)[0]));
            } else {
                JOptionPane.showMessageDialog(this,
                    "Selecciona un dibujo de la lista.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    // ---------------------------------------------------------------- helpers

    private static JLabel titulo(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private static JButton btn(String text) {
        JButton b = new JButton(text);
        b.setAlignmentX(LEFT_ALIGNMENT);
        return b;
    }

    private static JButton colorBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setAlignmentX(LEFT_ALIGNMENT);
        return b;
    }

    private static void fill(JComponent c, int height) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    }

    // ---------------------------------------------------------- public getters

    public String getHerramientaSeleccionada() {
        return (String) comboHerramienta.getSelectedItem();
    }

    public int    getNumLados()    { return sliderLados.getValue(); }
    public Color  getColorLinea()  { return colorLinea; }
    public Color  getColorRelleno(){ return colorRelleno; }
    public boolean isConRelleno()  { return chkRelleno.isSelected(); }
    public LienzoPanel getLienzo() { return lienzo; }

    public void actualizarListaDibujos(List<String[]> dibujos) {
        this.dibujosDB = dibujos;
        modeloLista.clear();
        for (String[] d : dibujos) {
            modeloLista.addElement(d[1] + "  [" + d[2].substring(0, 10) + "]");
        }
    }
}

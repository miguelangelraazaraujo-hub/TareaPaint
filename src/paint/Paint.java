package paint;

import paint.vista.VistaMain;
import javax.swing.SwingUtilities;

public class Paint {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VistaMain().setVisible(true));
    }
}

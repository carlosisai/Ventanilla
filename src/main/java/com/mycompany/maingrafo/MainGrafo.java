
package com.mycompany.maingrafo;
import javax.swing.SwingUtilities;
public class MainGrafo {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}


package cricarena.main;

import cricarena.gui.WelcomeFrame;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            WelcomeFrame welcome = new WelcomeFrame();
            welcome.setVisible(true);

        });
    }
}

import controller.ControllerMenu;
import javax.swing.SwingUtilities;

import view.*;
public class MainV3 {

    public static void main(){
        SwingUtilities.invokeLater(() -> {
        MenuPrincipal menu = new MenuPrincipal();
        new ControllerMenu(menu);
        menu.setVisible(true);
        });
    }
}


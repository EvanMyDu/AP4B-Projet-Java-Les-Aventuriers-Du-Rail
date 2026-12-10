import controller.ControllerMenu;
import javax.swing.SwingUtilities;

import view.*;
public class Main {

    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> {
        MenuPrincipal menu = new MenuPrincipal();
        new ControllerMenu(menu);
        menu.setVisible(true);
        });
    }
}


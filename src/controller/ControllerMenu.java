package controller;

import view.FenetrePrincipale;
import view.MenuPrincipal;

public class ControllerMenu {
    private final MenuPrincipal menu;

    public ControllerMenu(MenuPrincipal menu){
        this.menu = menu;
        initialiserListeners();

    }
    
    private void initialiserListeners(){
        menu.addJouerListener(e -> lancerPartie());
        menu.addQuitterListener(e -> quitterApplication());
    }

    public void lancerPartie(){
        menu.dispose();
        FenetrePrincipale fenetreJeu = new FenetrePrincipale();
        fenetreJeu.setVisible(true);
    }

    public void quitterApplication(){
        System.exit(0);
    }
}

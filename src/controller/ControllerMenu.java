package controller;
import java.util.ArrayList;
import java.util.List;


import model.Partie;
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
        menu.addChoixNbJoueurListener(e -> BoxJoueur());
    }

    public void lancerPartie(){
        menu.dispose();
        List<String> couleur =  new ArrayList<String>(List.of("#AB331D", "#4FAB1D", "#1D96AB", "#791DAB"));
        List<String> sublistCouleur = (menu.getPseudos().size() == 4) ? couleur : new ArrayList<>(couleur.subList(0, menu.getPseudos().size()));
        Partie partie = new Partie(menu.getPseudos(), sublistCouleur);
        ControllerPartie controleur = new ControllerPartie(partie);
        partie.demarrerPartie();


        FenetrePrincipale fenetreJeu = new FenetrePrincipale(partie, controleur);
        controleur.setVue(fenetreJeu);
        fenetreJeu.setVisible(true);

        controleur.piocherTicketInitial();
    }

    public void quitterApplication(){
        System.exit(0);
    }

    public void BoxJoueur(){
        menu.textBoxJoueur();
    }
}

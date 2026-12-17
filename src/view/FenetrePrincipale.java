package view;
import javax.swing.*;

import controller.ControllerPartie;
import model.Partie;

import java.awt.BorderLayout;


public class FenetrePrincipale extends JFrame{


    private final PanneauMain main;
    private final PanneauPioches pioches;
    private final PanneauPlateau plateau;
    private final PanneauScore score;
    
    public FenetrePrincipale(Partie partie, ControllerPartie controleur){
        setTitle("Les Aventuriers de L'UTBM");
        setDefaultCloseOperation(EXIT_ON_CLOSE); 
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        
        main = new PanneauMain(partie);
        pioches = new PanneauPioches(partie, controleur);
        plateau = new PanneauPlateau();
        score = new PanneauScore();

        add(main, BorderLayout.SOUTH);
        add(pioches, BorderLayout.EAST);
        add(score, BorderLayout.NORTH);
        add(plateau, BorderLayout.CENTER);

        
    }

    public PanneauPioches getPanneauPioches(){
        return pioches;
    }

    public PanneauMain getPanneauMain(){
        return main;
    }

    public void rafraichir(){
        main.rafraichir();
        pioches.rafraichir();
    }

    
}

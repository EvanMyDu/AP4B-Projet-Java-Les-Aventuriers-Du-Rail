package view;
import javax.swing.*;
import java.awt.BorderLayout;


public class FenetrePrincipale extends JFrame{

    private final PanneauMain main = new PanneauMain();
    private final PanneauPioches pioches = new PanneauPioches();
    private final PanneauPlateau plateau = new PanneauPlateau();
    private final PanneauScore score = new PanneauScore();
    
    public FenetrePrincipale(){
        setTitle("Les Aventuriers de L'UTBM");
        setDefaultCloseOperation(EXIT_ON_CLOSE); 
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        

        add(main, BorderLayout.SOUTH);
        add(pioches, BorderLayout.EAST);
        add(score, BorderLayout.NORTH);
        add(plateau, BorderLayout.CENTER);
    }

    
}

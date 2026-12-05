package view;

import java.awt.Color;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class PanneauPlateau extends JPanel{
    
    public PanneauPlateau(){
        setBackground(Color.LIGHT_GRAY);
        add(new JLabel("Plateau de Jeu"));
    }
}

package view;

import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;


import model.CarteTransport;
import model.Partie;

public class PanneauMain extends JPanel {
    private final Partie partie;

    public PanneauMain(Partie partie){
        this.partie = partie;
        setPreferredSize(new Dimension(0, 180));
        rafraichir();
    }


    public void rafraichir(){
        removeAll();
        setBackground(Color.decode(partie.getJoueurActuel().getCouleur()));
        JLabel nom = new JLabel("Main de " + partie.getJoueurActuel().getPseudo());
        nom.setForeground(Color.WHITE);
        add(nom);
        for (CarteTransport carte : partie.getJoueurActuel().getCartesEnMain()){
            add(new JButton(carte.getTypeTransport().toString()));
        }
        revalidate();
        repaint();
    }
}

package view;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.*;

import controller.ControllerPartie;
import model.CarteTransport;
import model.Partie;
public class PanneauPioches extends JPanel{
    private final Partie partie;
    private final JPanel panneauVisibles = new JPanel(new GridLayout(0,1,5,5));
    private final ControllerPartie controleur;

    public PanneauPioches(Partie partie, ControllerPartie controleur){
        this.partie = partie;
        this.controleur = controleur;
        setBackground(Color.GRAY);
        setPreferredSize(new Dimension(250, 0));
        add(new JLabel("Pioches et cartes visibles"));

        JButton pioche = new JButton("Pioche");
        pioche.addActionListener((e) -> {controleur.piocherCarteAveugle();});

        add(pioche, BorderLayout.NORTH);
        add(panneauVisibles, BorderLayout.CENTER);
        panneauVisibles.setOpaque(false);
        rafraichir();

    }

    public void rafraichir(){
        panneauVisibles.removeAll();
        
        for (CarteTransport carte : partie.getPiocheCartes().getCartesVisibles()){
            JButton carteVisibleButton = new JButton(carte.getTypeTransport().toString());
            carteVisibleButton.addActionListener(e -> {controleur.piocherCarteVisible(partie.getPiocheCartes().getCartesVisibles().indexOf(carte));});
            panneauVisibles.add(carteVisibleButton);
        }
        panneauVisibles.revalidate();
        panneauVisibles.repaint();
    }

    
}


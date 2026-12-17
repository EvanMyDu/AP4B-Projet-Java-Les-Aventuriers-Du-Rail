package view;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;


import controller.ControllerPartie;
import model.CarteTransport;
import model.CarteTicket;
import model.Partie;
public class PanneauPioches extends JPanel{
    private final Partie partie;
    private final JPanel panneauVisibles = new JPanel(new GridLayout(0,1,5,5));
    private final JPanel panneauTickets = new JPanel(new GridLayout(0,1,1,1));
    private final JButton piocheTicket = new JButton("Pioche Ticket");
    private final JButton piocheAveugle = new JButton("Pioche");
    private final ControllerPartie controleur;

    public PanneauPioches(Partie partie, ControllerPartie controleur){
        this.partie = partie;
        this.controleur = controleur;

        setLayout(new BorderLayout());
        setBackground(Color.decode("#0F0E0E"));
        setPreferredSize(new Dimension(250, 0));

        JPanel panneauHaut = new JPanel(new GridLayout(2, 1, 5, 5));
        panneauHaut.setOpaque(false);
        JLabel piocheLabel = new JLabel("Pioches et cartes visibles");
        piocheLabel.setForeground(Color.WHITE);
        panneauHaut.add(piocheLabel, SwingConstants.CENTER);

 
        piocheAveugle.addActionListener((e) -> {controleur.piocherCarteAveugle();});
        panneauHaut.add(piocheAveugle);

        piocheTicket.addActionListener(e -> {
            controleur.piocherTicket();
            ;});
        panneauTickets.add(new JLabel("Pioche Tickets"), SwingConstants.CENTER);
        panneauTickets.add(piocheTicket, BorderLayout.CENTER);
        panneauTickets.setOpaque(false);

        panneauVisibles.setOpaque(false);

        add(panneauHaut, BorderLayout.NORTH);
        add(panneauTickets, BorderLayout.SOUTH);
        add(panneauVisibles, BorderLayout.CENTER);
        
        
        rafraichir();

    }

    public List<CarteTicket> afficherChoixTicket(List<CarteTicket> tickets, int minAConserver){
        while(true){
        JCheckBox[] cases = new JCheckBox[tickets.size()];
        for (int i = 0; i < tickets.size(); i++){
            cases[i] = new JCheckBox("Ticket : " + tickets.get(i).getLieuDepart() + " -> " + tickets.get(i).getLieuArrivee() + " | " + tickets.get(i).getPoints() + " pts");
        }
        JOptionPane.showConfirmDialog(this, cases, "Choissisez au moins " + minAConserver + " ticket(s)", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE);

        

        List<CarteTicket> selected = new ArrayList<>();
        for (int i = 0; i < cases.length; i++){
            if (cases[i].isSelected()){
            selected.add(tickets.get(i));}
        }
        
            if (selected.size() >= minAConserver){
            
            return selected;
            }
    
        JOptionPane.showMessageDialog(this, "Il faut garder au moins " + minAConserver + " ticket(s)");
    }
}

    

    public void rafraichir() {
        panneauVisibles.removeAll();
        List<CarteTransport> visibles = partie.getPiocheCartes().getCartesVisibles();
        for (int i = 0; i < visibles.size(); i++) {
            CarteTransport carte = visibles.get(i);
            JButton carteVisibleButton = new JButton(carte.getTypeTransport().toString());
            carteVisibleButton.setEnabled(partie.peutPiocherCarteVisible(i));
            final int index = i;
            carteVisibleButton.addActionListener(e -> controleur.piocherCarteVisible(index));
            panneauVisibles.add(carteVisibleButton);
        }

        piocheAveugle.setEnabled(partie.peutPiocherAveugle());
        piocheTicket.setEnabled(partie.peutPiocherTickets());

        panneauVisibles.revalidate();
        panneauVisibles.repaint();
        panneauTickets.revalidate();
        panneauTickets.repaint();
    }

     
    
}


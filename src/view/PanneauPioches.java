package view;
import java.awt.BorderLayout;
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
    private final ControllerPartie controleur;

    public PanneauPioches(Partie partie, ControllerPartie controleur){
        this.partie = partie;
        this.controleur = controleur;

        setLayout(new BorderLayout());
        
        setPreferredSize(new Dimension(250, 0));

        JPanel panneauHaut = new JPanel(new GridLayout(2, 1, 5, 5));
        panneauHaut.setOpaque(false);
        panneauHaut.add(new JLabel("Pioches et cartes visibles"), SwingConstants.CENTER);

        JButton pioche = new JButton("Pioche");
        pioche.addActionListener((e) -> {controleur.piocherCarteAveugle();});
        panneauHaut.add(pioche);

        JButton piocheTicket = new JButton("Pioche Ticket");
        piocheTicket.addActionListener(e -> {
            ArrayList<CarteTicket> ticket = new ArrayList<>(controleur.piocherTicket());
            afficherChoixTicket(ticket, 1);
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

    public void afficherChoixTicket(ArrayList<CarteTicket> tickets, int minAConserver){
        JCheckBox[] cases = new JCheckBox[tickets.size()];
        for (int i = 0; i < tickets.size(); i++){
            cases[i] = new JCheckBox(tickets.get(i).toString());
        }
        int choix = JOptionPane.showConfirmDialog(this, cases, "Choissisez au moins " + minAConserver + " ticket(s)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (choix != JOptionPane.OK_OPTION){
            return;
        }

        List<CarteTicket> selected = new ArrayList<>();
        for (int i = 0; i < cases.length; i++){
            if (cases[i].isSelected()){
            selected.add(tickets.get(i));}
        }

        if (selected.size() >= minAConserver){
            controleur.validerTicketsEnCours(selected);
            return;
        }
        JOptionPane.showMessageDialog(this, "Il faut garder au moins " + minAConserver + " ticket(s)");
        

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


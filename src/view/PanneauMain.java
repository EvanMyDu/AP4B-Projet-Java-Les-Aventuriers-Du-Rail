package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import model.CarteTicket;
import model.CarteTransport;
import model.Partie;

public class PanneauMain extends JPanel {
    private final Partie partie;
    private final JPanel mainTransport = new JPanel(new GridLayout(0,4,5,5));
    private final JPanel mainTicket = new JPanel(new GridLayout(0, 1, 5, 5));
    private final JScrollPane scrollTransport = new JScrollPane(mainTransport);
    private final JScrollPane scrollTicket = new JScrollPane(mainTicket);

    public PanneauMain(Partie partie){
        this.partie = partie;
        setLayout(new GridLayout(1,2));
        setPreferredSize(new Dimension(0, 180));


        scrollTransport.setOpaque(false);
        scrollTransport.getViewport().setOpaque(false);
        scrollTicket.setOpaque(false);
        scrollTicket.getViewport().setOpaque(false);

        add(scrollTransport);
        add(scrollTicket);

        mainTicket.setOpaque(false);
        mainTransport.setOpaque(false);
        


        rafraichir();
    }


    public void rafraichir(){
        mainTicket.removeAll();
        mainTransport.removeAll();
        
        setBackground(Color.decode(partie.getJoueurActuel().getCouleur()));
        JLabel nom = new JLabel("Cartes Transport de " + partie.getJoueurActuel().getPseudo());
        nom.setForeground(Color.WHITE);
        mainTransport.add(nom);
        for (CarteTransport carte : partie.getJoueurActuel().getCartesEnMain()){
            mainTransport.add(new JButton(carte.getTypeTransport().toString()));
        }

        
        JLabel labelTicket = new JLabel("Tickets de " + partie.getJoueurActuel().getPseudo());
        mainTicket.add(labelTicket);
        labelTicket.setForeground(Color.WHITE);
        for (CarteTicket ticket : partie.getJoueurActuel().getTickets()){
            mainTicket.add(new JButton(ticket.getLieuDepart().toString() + " -> " + ticket.getLieuArrivee().toString() + " " + ticket.getPoints() + " pts"));
        }
        mainTransport.revalidate();
        mainTicket.revalidate();
        scrollTicket.revalidate();
        scrollTransport.revalidate();
        repaint();
        repaint();

    }
}

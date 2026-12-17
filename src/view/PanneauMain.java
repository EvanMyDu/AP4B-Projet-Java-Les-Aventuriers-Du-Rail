package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import model.CarteTicket;
import model.CarteTransport;
import model.Joueur;
import model.Partie;

public class PanneauMain extends JPanel {
    private final Partie partie;
    private final JPanel mainTransport = new JPanel(new GridLayout(0,3,5,5));
    private final JPanel mainTicket = new JPanel(new GridLayout(0, 1, 5, 5));
    private final JScrollPane scrollTransport = new JScrollPane(mainTransport);
    private final JScrollPane scrollTicket = new JScrollPane(mainTicket);

    private Icon iconBus;
    private Icon iconMarche;
    private Icon iconTrain;
    private Icon iconJoker;
    private Icon iconVelo;
    private Icon iconVoiture;

    private final int HAUTEUR_ICON = 144;
    private final int LARGEUR_ICON = 220;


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

    private Icon chargerIcon(String chemin, int largeur, int hauteur){
        java.net.URL url = getClass().getResource(chemin);
        if (url == null){
            System.err.println("Image Introuvable");
            return null;
        }
        ImageIcon brut = new ImageIcon(url);
        Image icon = brut.getImage().getScaledInstance(largeur, hauteur, Image.SCALE_SMOOTH);
        return new ImageIcon(icon);
    }

    private void chargerIcons(){
        iconBus = chargerIcon("/resources/images/iconBus.png",LARGEUR_ICON , HAUTEUR_ICON);
        iconTrain = chargerIcon("/resources/images/iconTrain.png",LARGEUR_ICON , HAUTEUR_ICON);
        iconMarche = chargerIcon("/resources/images/iconMarche.png",LARGEUR_ICON , HAUTEUR_ICON);
        iconVoiture = chargerIcon("/resources/images/iconVoiture.png",LARGEUR_ICON , HAUTEUR_ICON);
        iconVelo = chargerIcon("/resources/images/iconVelo.png",LARGEUR_ICON , HAUTEUR_ICON);
        iconJoker = chargerIcon("/resources/images/iconJoker.png",LARGEUR_ICON , HAUTEUR_ICON);
    }

    private JButton boutonCarte(Icon icon){
        JButton btn = new JButton(icon);
        btn.setPreferredSize(new Dimension(LARGEUR_ICON + 8, HAUTEUR_ICON + 8));
        btn.setMargin(new Insets(2, 2, 2, 2));
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 2, true));
        return btn;
    }
    
    public void afficherJoueur(Joueur j){
        mainTicket.removeAll();
        mainTransport.removeAll();
        
        setBackground(Color.decode("#0F0E0E"));

        chargerIcons();


        for (CarteTransport carte : j.getCartesEnMain()){
            switch (carte.getTypeTransport()) {
                case BUS:
                    mainTransport.add(boutonCarte(iconBus));
                    break;
                case MARCHE:
                    mainTransport.add(boutonCarte(iconMarche));
                    break;
                case VOITURE:
                    mainTransport.add(boutonCarte(iconVoiture));
                    break;
                case TRAIN:
                    mainTransport.add(boutonCarte(iconTrain));
                    break;
                case VELO:
                    mainTransport.add(boutonCarte(iconVelo));
                    break;
                case JOKER:
                    mainTransport.add(boutonCarte(iconJoker));
                    break;
                default:
                    break;
            }
            
        }

        scrollTransport.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Color.decode(j.getCouleur()), 3),
        "Cartes Transport — " + j.getPseudo(),
        javax.swing.border.TitledBorder.LEFT,
        javax.swing.border.TitledBorder.TOP,
        null,
        Color.decode(j.getCouleur())
        ));
        

        scrollTicket.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Color.decode(j.getCouleur()), 3),
        "Tickets — " + j.getPseudo(),
        javax.swing.border.TitledBorder.LEFT,
        javax.swing.border.TitledBorder.TOP,
        null,
        Color.decode(j.getCouleur())
        ));

        for (CarteTicket ticket : j.getTickets()){
            mainTicket.add(new JButton(ticket.getLieuDepart().toString() + " -> " + ticket.getLieuArrivee().toString() + " " + ticket.getPoints() + " pts"));
        }
        mainTransport.revalidate();
        mainTicket.revalidate();
        scrollTicket.revalidate();
        scrollTransport.revalidate();
        repaint();
        repaint();

    }

    public void rafraichir(){
        afficherJoueur(partie.getJoueurActuel());
    }
}

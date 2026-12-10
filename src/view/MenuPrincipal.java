package view;


import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class MenuPrincipal extends JFrame {
    
    private final JButton jouer;
    private final JButton quitter;
    private final JComboBox<Integer> choixNbJoueur;
    private final JPanel eastPanel;
    private final JTextField[] champsPseudos = new JTextField[4];

    public MenuPrincipal(){
        setTitle("Les Aventuriers de L'UTBM - Menu Principal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        Color backgColor = new Color(23, 30, 71);
        setBackground(Color.BLACK);
        JPanel panel = new JPanel(new BorderLayout());
        JPanel centrePanel = new JPanel(new GridBagLayout());
        eastPanel = new JPanel(new GridLayout(6,1,0,20));
        
        panel.setBackground(backgColor);
        centrePanel.setBackground(backgColor);
        eastPanel.setBackground(backgColor);
        eastPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 60));

        ImageIcon titre = new ImageIcon(getClass().getResource("/resources/images/titre.png"));
        JLabel nordPanel = new JLabel(titre, SwingConstants.CENTER);
        
        JPanel panelBouton = new JPanel(new GridLayout(2, 1, 0, 20));
        panelBouton.setOpaque(false);

        jouer = new JButton("Jouer");
        jouer.setPreferredSize(new Dimension(300, 80));
        panelBouton.add(jouer);

        quitter = new JButton("Quitter");
        quitter.setPreferredSize(new Dimension(300, 80));
        panelBouton.add(quitter);

        Integer[] nb = {2, 3, 4};
        JLabel nombreJoueur = new JLabel("Nombre de Joueurs : ");
        nombreJoueur.setForeground(Color.WHITE);
        choixNbJoueur = new JComboBox<>(nb);
        choixNbJoueur.setPreferredSize(new Dimension(200, 40));
        eastPanel.add(nombreJoueur);
        eastPanel.add(choixNbJoueur);

        for (int i =0; i < champsPseudos.length; i++){
            champsPseudos[i] = new JTextField("Joueur " + (i+1));
            eastPanel.add(champsPseudos[i]);
        }
        panel.add(eastPanel, BorderLayout.EAST);

        textBoxJoueur();
        centrePanel.add(panelBouton);
        panel.add(centrePanel, BorderLayout.CENTER);
        panel.add(nordPanel, BorderLayout.NORTH);

        getContentPane().add(panel);

    }

    public void textBoxJoueur(){
        int nbJoueurs = (Integer) choixNbJoueur.getSelectedItem();
        for (int i = 0; i < champsPseudos.length; i++){
            boolean actif = (i < nbJoueurs);
            champsPseudos[i].setVisible(actif);
            champsPseudos[i].setEnabled(actif);
        }
        eastPanel.revalidate();
        eastPanel.repaint();
    }

    public void addChoixNbJoueurListener(ActionListener listener){
        choixNbJoueur.addActionListener(listener);
    }

    public void addJouerListener(ActionListener listener){
        jouer.addActionListener(listener);
    }

    public void addQuitterListener(ActionListener listener){
        quitter.addActionListener(listener);
    }

    public ArrayList<String> getPseudos(){
        ArrayList<String> pseudos = new ArrayList<>();
        int nbJoueurs = (Integer) choixNbJoueur.getSelectedItem();       
        for(int i= 0; i < (nbJoueurs); i++){
            pseudos.add(champsPseudos[i].getText());
        }
        return pseudos;
    }
}

package view;


import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MenuPrincipal extends JFrame {
    
    private JButton jouer;
    private JButton quitter;

    public MenuPrincipal(){
        setTitle("Les Aventuriers de L'UTBM - Menu Principal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        Color backgColor = new Color(23, 30, 71);
        setBackground(Color.BLACK);
        JPanel panel = new JPanel(new BorderLayout());
        JPanel centrePanel = new JPanel(new GridBagLayout());
        panel.setBackground(backgColor);
        centrePanel.setBackground(backgColor);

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
        

        centrePanel.add(panelBouton);
        panel.add(centrePanel, BorderLayout.CENTER);
        panel.add(nordPanel, BorderLayout.NORTH);

        getContentPane().add(panel);

    }

    public void addJouerListener(ActionListener listener){
        jouer.addActionListener(listener);
    }

    public void addQuitterListener(ActionListener listener){
        quitter.addActionListener(listener);
    }
}

package view;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.*;
public class PanneauPioches extends JPanel{
    
    public PanneauPioches(){
        setBackground(Color.GRAY);
        setPreferredSize(new Dimension(250, 0));
        add(new JLabel("Pioches et cartes visibles"));

        add(new JButton("Pioche Aveugle"));
    }
}

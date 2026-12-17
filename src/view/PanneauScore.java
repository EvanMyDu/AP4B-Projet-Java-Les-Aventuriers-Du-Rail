package view;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class PanneauScore extends JPanel {
    
    public PanneauScore(){
        setBackground(Color.decode("#0F0E0E"));
        setPreferredSize(new Dimension(0, 60));
        JLabel scoreLabel = new JLabel("Score");
        scoreLabel.setForeground(Color.WHITE);
        add(scoreLabel);
    }
}

package view;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class PanneauScore extends JPanel {
    
    public PanneauScore(){
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(0, 60));
        add(new JLabel("Score"));
    }
}

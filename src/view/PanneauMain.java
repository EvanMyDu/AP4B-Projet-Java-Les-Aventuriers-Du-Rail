package view;

import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class PanneauMain extends JPanel {
    public PanneauMain(){
        setBackground(Color.darkGray);
        setPreferredSize(new Dimension(0, 180));
        add(new JLabel("Main"));
    }
}

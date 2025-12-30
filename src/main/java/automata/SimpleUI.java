package automata;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SimpleUI extends JFrame {
    private JTextField statesField;
    private JTextField alphabetField;
    private JTextField startStateField;
    private JTextField finalStatesField;
    private JTextArea transitionsArea;
    
    public SimpleUI() {
        setTitle("NFA Input Test");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());
        
        // Create simple input fields
        add(new JLabel("States:"));
        statesField = new JTextField("q0,q1,q2");
        statesField.setPreferredSize(new Dimension(200, 25));
        add(statesField);
        
        add(new JLabel("Alphabet:"));
        alphabetField = new JTextField("a,b");
        alphabetField.setPreferredSize(new Dimension(200, 25));
        add(alphabetField);
        
        add(new JLabel("Start:"));
        startStateField = new JTextField("q0");
        startStateField.setPreferredSize(new Dimension(200, 25));
        add(startStateField);
        
        add(new JLabel("Final:"));
        finalStatesField = new JTextField("q2");
        finalStatesField.setPreferredSize(new Dimension(200, 25));
        add(finalStatesField);
        
        add(new JLabel("Transitions:"));
        transitionsArea = new JTextArea("q0,a,q1\nq1,b,q2", 5, 20);
        add(new JScrollPane(transitionsArea));
        
        JButton testButton = new JButton("Test Input");
        testButton.addActionListener(e -> {
            System.out.println("States: " + statesField.getText());
            System.out.println("Alphabet: " + alphabetField.getText());
            System.out.println("Start: " + startStateField.getText());
            System.out.println("Final: " + finalStatesField.getText());
            System.out.println("Transitions: " + transitionsArea.getText());
        });
        add(testButton);
        
        pack();
        setLocationRelativeTo(null);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimpleUI().setVisible(true));
    }
}
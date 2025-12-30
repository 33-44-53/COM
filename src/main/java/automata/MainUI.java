package automata;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;

/**
 * Main UI for NFA to DFA conversion application
 */
public class MainUI extends JFrame {
    
    // Input components
    private JTextField statesField;
    private JTextField alphabetField;
    private JTextField startStateField;
    private JTextField finalStatesField;
    private JTextArea transitionsArea;
    
    // Graph panels
    private GraphPanel nfaPanel;
    private GraphPanel dfaPanel;
    private GraphPanel minDfaPanel;
    
    // Output components
    private JTable nfaTable;
    private JTable dfaTable;
    private JTable minDfaTable;
    
    public MainUI() {
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("NFA to DFA Converter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Set colorful look
        getContentPane().setBackground(new Color(240, 248, 255));
        
        // Create main panels
        JPanel inputPanel = createInputPanel();
        JPanel graphPanel = createGraphPanel();
        JPanel outputPanel = createOutputPanel();
        
        // Add panels to frame
        add(inputPanel, BorderLayout.WEST);
        add(graphPanel, BorderLayout.CENTER);
        add(outputPanel, BorderLayout.SOUTH);
        
        pack();
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
    
    /**
     * Create input panel for NFA specification
     */
    private JPanel createInputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("NFA Input"));
        panel.setPreferredSize(new Dimension(300, 600));
        panel.setBackground(new Color(255, 250, 240));
        
        // States input
        panel.add(new JLabel("States (comma-separated):"));
        statesField = new JTextField("q0,q1,q2");
        statesField.setMaximumSize(new Dimension(280, 25));
        panel.add(statesField);
        panel.add(Box.createVerticalStrut(10));
        
        // Alphabet input
        panel.add(new JLabel("Alphabet (comma-separated):"));
        alphabetField = new JTextField("a,b");
        alphabetField.setMaximumSize(new Dimension(280, 25));
        panel.add(alphabetField);
        panel.add(Box.createVerticalStrut(10));
        
        // Start state input
        panel.add(new JLabel("Start State:"));
        startStateField = new JTextField("q0");
        startStateField.setMaximumSize(new Dimension(280, 25));
        panel.add(startStateField);
        panel.add(Box.createVerticalStrut(10));
        
        // Final states input
        panel.add(new JLabel("Final States (comma-separated):"));
        finalStatesField = new JTextField("q2");
        finalStatesField.setMaximumSize(new Dimension(280, 25));
        panel.add(finalStatesField);
        panel.add(Box.createVerticalStrut(10));
        
        // Transitions input
        panel.add(new JLabel("Transitions (from,symbol,to per line):"));
        transitionsArea = new JTextArea("q0,a,q0\nq0,a,q1\nq0,b,q0\nq1,b,q2\nq2,a,q2\nq2,b,q2", 8, 20);
        transitionsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(transitionsArea);
        scrollPane.setMaximumSize(new Dimension(280, 150));
        panel.add(scrollPane);
        panel.add(Box.createVerticalStrut(10));
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(255, 250, 240));
        
        JButton convertButton = new JButton("Convert");
        convertButton.setBackground(new Color(100, 200, 100));
        convertButton.setForeground(Color.WHITE);
        convertButton.addActionListener(new ConvertButtonListener());
        buttonPanel.add(convertButton);
        
        JButton clearButton = new JButton("Clear");
        clearButton.setBackground(new Color(200, 100, 100));
        clearButton.setForeground(Color.WHITE);
        clearButton.addActionListener(e -> clearAll());
        buttonPanel.add(clearButton);
        
        panel.add(buttonPanel);
        
        return panel;
    }
    
    /**
     * Create graph visualization panel
     */
    private JPanel createGraphPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 245, 255));
        
        nfaPanel = new GraphPanel("Original NFA");
        nfaPanel.setBackground(new Color(255, 240, 240));
        dfaPanel = new GraphPanel("Converted DFA");
        dfaPanel.setBackground(new Color(240, 255, 240));
        minDfaPanel = new GraphPanel("Minimized DFA");
        minDfaPanel.setBackground(new Color(240, 240, 255));
        
        panel.add(nfaPanel);
        panel.add(dfaPanel);
        panel.add(minDfaPanel);
        
        return panel;
    }
    
    /**
     * Create output panel for transition tables
     */
    private JPanel createOutputPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Transition Tables"));
        panel.setPreferredSize(new Dimension(1200, 200));
        panel.setBackground(new Color(250, 250, 250));
        
        // NFA table
        JPanel nfaTablePanel = createTablePanel("NFA Transition Table", new Color(255, 240, 240));
        nfaTable = new JTable();
        styleTable(nfaTable, new Color(255, 230, 230));
        nfaTablePanel.add(new JScrollPane(nfaTable), BorderLayout.CENTER);
        
        // DFA table
        JPanel dfaTablePanel = createTablePanel("DFA Transition Table", new Color(240, 255, 240));
        dfaTable = new JTable();
        styleTable(dfaTable, new Color(230, 255, 230));
        dfaTablePanel.add(new JScrollPane(dfaTable), BorderLayout.CENTER);
        
        // Minimized DFA table
        JPanel minDfaTablePanel = createTablePanel("Minimized DFA Transition Table", new Color(240, 240, 255));
        minDfaTable = new JTable();
        styleTable(minDfaTable, new Color(230, 230, 255));
        minDfaTablePanel.add(new JScrollPane(minDfaTable), BorderLayout.CENTER);
        
        panel.add(nfaTablePanel);
        panel.add(dfaTablePanel);
        panel.add(minDfaTablePanel);
        
        return panel;
    }
    
    private JPanel createTablePanel(String title, Color bgColor) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.setBackground(bgColor);
        return panel;
    }
    
    private void styleTable(JTable table, Color bgColor) {
        table.setBackground(bgColor);
        table.setGridColor(Color.GRAY);
        table.setShowGrid(true);
        table.getTableHeader().setBackground(new Color(200, 200, 200));
        table.getTableHeader().setForeground(Color.BLACK);
        table.setFont(new Font("Monospaced", Font.PLAIN, 11));
    }
    
    /**
     * Convert button action listener
     */
    private class ConvertButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                // Parse input and create NFA
                NFA nfa = parseNFA();
                
                // Convert NFA to DFA
                DFA dfa = NfaToDfaConverter.convert(nfa);
                
                // Minimize DFA
                DFA minDfa = DfaMinimizer.minimize(dfa);
                
                // Update visualizations
                nfaPanel.setAutomaton(nfa);
                dfaPanel.setAutomaton(dfa);
                minDfaPanel.setAutomaton(minDfa);
                
                // Update transition tables
                updateTable(nfaTable, createTableModel(nfa));
                updateTable(dfaTable, createTableModel(dfa));
                updateTable(minDfaTable, createTableModel(minDfa));
                
                JOptionPane.showMessageDialog(MainUI.this, 
                    "Conversion completed successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(MainUI.this, 
                    "Error: " + ex.getMessage(), 
                    "Input Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Parse NFA from input fields
     */
    private NFA parseNFA() throws Exception {
        // Parse states
        Set<State> states = new HashSet<>();
        Map<String, State> stateMap = new HashMap<>();
        String[] stateNames = statesField.getText().trim().split(",");
        
        if (stateNames.length == 0 || stateNames[0].trim().isEmpty()) {
            throw new Exception("States cannot be empty");
        }
        
        // Parse final states first
        Set<String> finalStateNames = new HashSet<>();
        String[] finalNames = finalStatesField.getText().trim().split(",");
        for (String name : finalNames) {
            if (!name.trim().isEmpty()) {
                finalStateNames.add(name.trim());
            }
        }
        
        // Create state objects
        for (String name : stateNames) {
            name = name.trim();
            if (!name.isEmpty()) {
                boolean isFinal = finalStateNames.contains(name);
                State state = new State(name, isFinal);
                states.add(state);
                stateMap.put(name, state);
            }
        }
        
        // Parse alphabet
        Set<Character> alphabet = new HashSet<>();
        String[] symbols = alphabetField.getText().trim().split(",");
        for (String symbol : symbols) {
            symbol = symbol.trim();
            if (symbol.length() == 1) {
                alphabet.add(symbol.charAt(0));
            } else if (!symbol.isEmpty()) {
                throw new Exception("Alphabet symbols must be single characters");
            }
        }
        
        // Parse start state
        String startStateName = startStateField.getText().trim();
        State startState = stateMap.get(startStateName);
        if (startState == null) {
            throw new Exception("Start state '" + startStateName + "' not found in states");
        }
        
        // Parse transitions
        Map<State, Map<Character, Set<State>>> transitions = new HashMap<>();
        String[] transitionLines = transitionsArea.getText().trim().split("\n");
        
        for (String line : transitionLines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            
            String[] parts = line.split(",");
            if (parts.length != 3) {
                throw new Exception("Invalid transition format: " + line + " (expected: from,symbol,to)");
            }
            
            String fromName = parts[0].trim();
            String symbolStr = parts[1].trim();
            String toName = parts[2].trim();
            
            State fromState = stateMap.get(fromName);
            State toState = stateMap.get(toName);
            
            if (fromState == null) {
                throw new Exception("State '" + fromName + "' not found");
            }
            if (toState == null) {
                throw new Exception("State '" + toName + "' not found");
            }
            if (symbolStr.length() != 1) {
                throw new Exception("Transition symbol must be a single character: " + symbolStr);
            }
            
            char symbol = symbolStr.charAt(0);
            if (!alphabet.contains(symbol)) {
                throw new Exception("Symbol '" + symbol + "' not in alphabet");
            }
            
            transitions.computeIfAbsent(fromState, k -> new HashMap<>())
                      .computeIfAbsent(symbol, k -> new HashSet<>())
                      .add(toState);
        }
        
        Set<State> finalStates = new HashSet<>();
        for (State state : states) {
            if (state.isFinal()) {
                finalStates.add(state);
            }
        }
        
        return new NFA(states, alphabet, startState, finalStates, transitions);
    }
    
    /**
     * Clear all input and output
     */
    private void clearAll() {
        statesField.setText("");
        alphabetField.setText("");
        startStateField.setText("");
        finalStatesField.setText("");
        transitionsArea.setText("");
        
        // Clear tables
        nfaTable.setModel(new javax.swing.table.DefaultTableModel());
        dfaTable.setModel(new javax.swing.table.DefaultTableModel());
        minDfaTable.setModel(new javax.swing.table.DefaultTableModel());
        
        nfaPanel.repaint();
        dfaPanel.repaint();
        minDfaPanel.repaint();
    }
    
    /**
     * Create table model for NFA
     */
    private javax.swing.table.TableModel createTableModel(NFA nfa) {
        Set<Character> alphabet = nfa.getAlphabet();
        Set<State> states = nfa.getStates();
        
        // Create column names
        String[] columns = new String[alphabet.size() + 1];
        columns[0] = "State";
        int col = 1;
        for (char symbol : alphabet) {
            columns[col++] = String.valueOf(symbol);
        }
        
        // Create data
        Object[][] data = new Object[states.size()][alphabet.size() + 1];
        int row = 0;
        for (State state : states) {
            data[row][0] = state.getName() + (state.isFinal() ? "*" : "");
            col = 1;
            for (char symbol : alphabet) {
                Set<State> nextStates = nfa.getNextStates(state, symbol);
                if (nextStates.isEmpty()) {
                    data[row][col] = "-";
                } else {
                    data[row][col] = "{" + nextStates.stream()
                            .map(State::getName)
                            .reduce((a, b) -> a + "," + b)
                            .orElse("") + "}";
                }
                col++;
            }
            row++;
        }
        
        return new javax.swing.table.DefaultTableModel(data, columns);
    }
    
    /**
     * Create table model for DFA
     */
    private javax.swing.table.TableModel createTableModel(DFA dfa) {
        Set<Character> alphabet = dfa.getAlphabet();
        Set<State> states = dfa.getStates();
        
        // Create column names
        String[] columns = new String[alphabet.size() + 1];
        columns[0] = "State";
        int col = 1;
        for (char symbol : alphabet) {
            columns[col++] = String.valueOf(symbol);
        }
        
        // Create data
        Object[][] data = new Object[states.size()][alphabet.size() + 1];
        int row = 0;
        for (State state : states) {
            data[row][0] = state.getName() + (state.isFinal() ? "*" : "");
            col = 1;
            for (char symbol : alphabet) {
                State nextState = dfa.getNextState(state, symbol);
                data[row][col] = nextState != null ? nextState.getName() : "-";
                col++;
            }
            row++;
        }
        
        return new javax.swing.table.DefaultTableModel(data, columns);
    }
    
    /**
     * Update table with new model
     */
    private void updateTable(JTable table, javax.swing.table.TableModel model) {
        table.setModel(model);
        table.revalidate();
        table.repaint();
    }
    
    /**
     * Main method to run the application
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainUI().setVisible(true);
        });
    }
}
package automata;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

/**
 * Custom panel for drawing automata graphs
 */
public class GraphPanel extends JPanel {
    private List<Transition> transitions;
    private Set<State> states;
    private State startState;
    private Set<State> finalStates;
    private String title;
    
    // Layout parameters
    private static final int STATE_RADIUS = 25;
    private static final int PANEL_WIDTH = 400;
    private static final int PANEL_HEIGHT = 300;
    private static final int MARGIN = 60;
    
    public GraphPanel(String title) {
        this.title = title;
        this.transitions = new ArrayList<>();
        this.states = new HashSet<>();
        this.finalStates = new HashSet<>();
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createTitledBorder(title));
    }
    
    public void setAutomaton(NFA nfa) {
        this.transitions = nfa.getAllTransitions();
        this.states = nfa.getStates();
        this.startState = nfa.getStartState();
        this.finalStates = nfa.getFinalStates();
        repaint();
    }
    
    public void setAutomaton(DFA dfa) {
        this.transitions = dfa.getAllTransitions();
        this.states = dfa.getStates();
        this.startState = dfa.getStartState();
        this.finalStates = dfa.getFinalStates();
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (states.isEmpty()) return;
        
        // Calculate state positions
        Map<State, Point> positions = calculateStatePositions();
        
        // Draw transitions first (so they appear behind states)
        drawTransitions(g2d, positions);
        
        // Draw states
        drawStates(g2d, positions);
    }
    
    /**
     * Calculate positions for states in a circular layout
     */
    private Map<State, Point> calculateStatePositions() {
        Map<State, Point> positions = new HashMap<>();
        List<State> stateList = new ArrayList<>(states);
        
        int width = getWidth() > 0 ? getWidth() : PANEL_WIDTH;
        int height = getHeight() > 0 ? getHeight() : PANEL_HEIGHT;
        
        if (stateList.size() == 1) {
            positions.put(stateList.get(0), new Point(width / 2, height / 2));
            return positions;
        }
        
        // Arrange states in a circle that fits the panel
        int centerX = width / 2;
        int centerY = height / 2;
        int radius = Math.min(centerX - STATE_RADIUS - 20, centerY - STATE_RADIUS - 20);
        radius = Math.max(radius, 50); // Minimum radius
        
        for (int i = 0; i < stateList.size(); i++) {
            double angle = 2 * Math.PI * i / stateList.size() - Math.PI / 2; // Start from top
            int x = centerX + (int) (radius * Math.cos(angle));
            int y = centerY + (int) (radius * Math.sin(angle));
            positions.put(stateList.get(i), new Point(x, y));
        }
        
        return positions;
    }
    
    /**
     * Draw all states
     */
    private void drawStates(Graphics2D g2d, Map<State, Point> positions) {
        for (State state : states) {
            Point pos = positions.get(state);
            
            // Draw state circle
            g2d.setColor(Color.WHITE);
            g2d.fillOval(pos.x - STATE_RADIUS, pos.y - STATE_RADIUS, 
                        2 * STATE_RADIUS, 2 * STATE_RADIUS);
            
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(pos.x - STATE_RADIUS, pos.y - STATE_RADIUS, 
                        2 * STATE_RADIUS, 2 * STATE_RADIUS);
            
            // Draw double circle for final states
            if (finalStates.contains(state)) {
                g2d.drawOval(pos.x - STATE_RADIUS + 4, pos.y - STATE_RADIUS + 4, 
                           2 * STATE_RADIUS - 8, 2 * STATE_RADIUS - 8);
            }
            
            // Draw state name
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            FontMetrics fm = g2d.getFontMetrics();
            String name = state.getName();
            int textWidth = fm.stringWidth(name);
            int textHeight = fm.getHeight();
            g2d.drawString(name, pos.x - textWidth / 2, pos.y + textHeight / 4);
            
            // Draw start arrow
            if (state.equals(startState)) {
                drawStartArrow(g2d, pos);
            }
        }
    }
    
    /**
     * Draw start state arrow
     */
    private void drawStartArrow(Graphics2D g2d, Point statePos) {
        int arrowLength = 40;
        int startX = statePos.x - STATE_RADIUS - arrowLength;
        int startY = statePos.y;
        int endX = statePos.x - STATE_RADIUS;
        int endY = statePos.y;
        
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(startX, startY, endX, endY);
        
        // Arrow head
        int[] xPoints = {endX, endX - 8, endX - 8};
        int[] yPoints = {endY, endY - 4, endY + 4};
        g2d.fillPolygon(xPoints, yPoints, 3);
    }
    
    /**
     * Draw all transitions
     */
    private void drawTransitions(Graphics2D g2d, Map<State, Point> positions) {
        // Group transitions by from-to state pairs
        Map<String, List<Character>> edgeLabels = new HashMap<>();
        
        for (Transition t : transitions) {
            String key = t.getFrom().getName() + "->" + t.getTo().getName();
            edgeLabels.computeIfAbsent(key, k -> new ArrayList<>()).add(t.getSymbol());
        }
        
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.setColor(Color.BLACK);
        
        for (String edge : edgeLabels.keySet()) {
            String[] parts = edge.split("->");
            State from = findStateByName(parts[0]);
            State to = findStateByName(parts[1]);
            
            if (from != null && to != null) {
                List<Character> symbols = edgeLabels.get(edge);
                String label = symbols.stream()
                        .map(String::valueOf)
                        .reduce((a, b) -> a + "," + b)
                        .orElse("");
                
                if (from.equals(to)) {
                    drawSelfLoop(g2d, positions.get(from), label);
                } else {
                    drawTransitionArrow(g2d, positions.get(from), positions.get(to), label);
                }
            }
        }
    }
    
    /**
     * Draw self-loop transition
     */
    private void drawSelfLoop(Graphics2D g2d, Point statePos, String label) {
        int loopRadius = 20;
        int centerX = statePos.x;
        int centerY = statePos.y - STATE_RADIUS - loopRadius;
        
        // Ensure loop stays within panel bounds
        int height = getHeight() > 0 ? getHeight() : PANEL_HEIGHT;
        if (centerY - loopRadius < 10) {
            centerY = statePos.y + STATE_RADIUS + loopRadius;
        }
        
        g2d.drawOval(centerX - loopRadius, centerY - loopRadius, 
                    2 * loopRadius, 2 * loopRadius);
        
        // Arrow head
        int arrowX = centerX + loopRadius - 4;
        int arrowY = centerY;
        int[] xPoints = {arrowX, arrowX - 5, arrowX - 5};
        int[] yPoints = {arrowY, arrowY - 2, arrowY + 2};
        g2d.fillPolygon(xPoints, yPoints, 3);
        
        // Label
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(label);
        g2d.drawString(label, centerX - textWidth / 2, centerY - loopRadius - 3);
    }
    
    /**
     * Draw transition arrow between two states
     */
    private void drawTransitionArrow(Graphics2D g2d, Point from, Point to, String label) {
        // Calculate edge points on state circles
        double angle = Math.atan2(to.y - from.y, to.x - from.x);
        
        int fromX = from.x + (int) (STATE_RADIUS * Math.cos(angle));
        int fromY = from.y + (int) (STATE_RADIUS * Math.sin(angle));
        int toX = to.x - (int) (STATE_RADIUS * Math.cos(angle));
        int toY = to.y - (int) (STATE_RADIUS * Math.sin(angle));
        
        // Draw line
        g2d.drawLine(fromX, fromY, toX, toY);
        
        // Draw arrow head
        double arrowAngle = angle + Math.PI;
        int[] xPoints = {
            toX,
            toX + (int) (10 * Math.cos(arrowAngle + 0.3)),
            toX + (int) (10 * Math.cos(arrowAngle - 0.3))
        };
        int[] yPoints = {
            toY,
            toY + (int) (10 * Math.sin(arrowAngle + 0.3)),
            toY + (int) (10 * Math.sin(arrowAngle - 0.3))
        };
        g2d.fillPolygon(xPoints, yPoints, 3);
        
        // Draw label
        g2d.setFont(new Font("Arial", Font.PLAIN, 11));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(label);
        int midX = (fromX + toX) / 2;
        int midY = (fromY + toY) / 2;
        
        // Offset label slightly from the line
        int offsetX = (int) (15 * Math.cos(angle + Math.PI / 2));
        int offsetY = (int) (15 * Math.sin(angle + Math.PI / 2));
        
        g2d.setColor(Color.WHITE);
        g2d.fillRect(midX + offsetX - textWidth / 2 - 2, midY + offsetY - fm.getHeight() / 2 - 1,
                    textWidth + 4, fm.getHeight() + 2);
        g2d.setColor(Color.BLACK);
        g2d.drawString(label, midX + offsetX - textWidth / 2, midY + offsetY + fm.getHeight() / 4);
    }
    
    /**
     * Find state by name
     */
    private State findStateByName(String name) {
        return states.stream()
                .filter(s -> s.getName().equals(name))
                .findFirst()
                .orElse(null);
    }
}
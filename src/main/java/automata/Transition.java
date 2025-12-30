package automata;

/**
 * Represents a transition in an automaton
 */
public class Transition {
    private final State from;
    private final char symbol;
    private final State to;
    
    public Transition(State from, char symbol, State to) {
        this.from = from;
        this.symbol = symbol;
        this.to = to;
    }
    
    public State getFrom() {
        return from;
    }
    
    public char getSymbol() {
        return symbol;
    }
    
    public State getTo() {
        return to;
    }
    
    @Override
    public String toString() {
        return from + " --" + symbol + "--> " + to;
    }
}
package automata;

import java.util.Objects;

/**
 * Represents a state in an automaton
 */
public class State {
    private final String name;
    private final boolean isFinal;
    
    public State(String name, boolean isFinal) {
        this.name = name;
        this.isFinal = isFinal;
    }
    
    public String getName() {
        return name;
    }
    
    public boolean isFinal() {
        return isFinal;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        State state = (State) obj;
        return Objects.equals(name, state.name);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
    
    @Override
    public String toString() {
        return name;
    }
}
package automata;

import java.util.*;

/**
 * Deterministic Finite Automaton implementation
 */
public class DFA {
    private final Set<State> states;
    private final Set<Character> alphabet;
    private final State startState;
    private final Set<State> finalStates;
    private final Map<State, Map<Character, State>> transitions;
    
    public DFA(Set<State> states, Set<Character> alphabet, State startState,
               Set<State> finalStates, Map<State, Map<Character, State>> transitions) {
        this.states = new HashSet<>(states);
        this.alphabet = new HashSet<>(alphabet);
        this.startState = startState;
        this.finalStates = new HashSet<>(finalStates);
        this.transitions = new HashMap<>(transitions);
    }
    
    public Set<State> getStates() {
        return new HashSet<>(states);
    }
    
    public Set<Character> getAlphabet() {
        return new HashSet<>(alphabet);
    }
    
    public State getStartState() {
        return startState;
    }
    
    public Set<State> getFinalStates() {
        return new HashSet<>(finalStates);
    }
    
    public Map<State, Map<Character, State>> getTransitions() {
        return new HashMap<>(transitions);
    }
    
    /**
     * Get the next state from a given state on a given symbol
     */
    public State getNextState(State state, char symbol) {
        return transitions.getOrDefault(state, new HashMap<>()).get(symbol);
    }
    
    /**
     * Get all transitions as a list for visualization
     */
    public List<Transition> getAllTransitions() {
        List<Transition> result = new ArrayList<>();
        for (State from : transitions.keySet()) {
            for (Character symbol : transitions.get(from).keySet()) {
                State to = transitions.get(from).get(symbol);
                if (to != null) {
                    result.add(new Transition(from, symbol, to));
                }
            }
        }
        return result;
    }
    
    /**
     * Get transition table as string for display
     */
    public String getTransitionTable() {
        StringBuilder sb = new StringBuilder();
        sb.append("State\t");
        for (char symbol : alphabet) {
            sb.append(symbol).append("\t");
        }
        sb.append("\n");
        
        for (State state : states) {
            sb.append(state.getName());
            if (state.isFinal()) sb.append("*");
            sb.append("\t");
            
            for (char symbol : alphabet) {
                State next = getNextState(state, symbol);
                sb.append(next != null ? next.getName() : "-").append("\t");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
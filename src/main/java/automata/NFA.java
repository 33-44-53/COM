package automata;

import java.util.*;

/**
 * Non-Deterministic Finite Automaton implementation
 */
public class NFA {
    private final Set<State> states;
    private final Set<Character> alphabet;
    private final State startState;
    private final Set<State> finalStates;
    private final Map<State, Map<Character, Set<State>>> transitions;
    
    public NFA(Set<State> states, Set<Character> alphabet, State startState, 
               Set<State> finalStates, Map<State, Map<Character, Set<State>>> transitions) {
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
    
    public Map<State, Map<Character, Set<State>>> getTransitions() {
        return new HashMap<>(transitions);
    }
    
    /**
     * Get all states reachable from a given state on a given symbol
     */
    public Set<State> getNextStates(State state, char symbol) {
        return transitions.getOrDefault(state, new HashMap<>())
                         .getOrDefault(symbol, new HashSet<>());
    }
    
    /**
     * Get all transitions as a list for visualization
     */
    public List<Transition> getAllTransitions() {
        List<Transition> result = new ArrayList<>();
        for (State from : transitions.keySet()) {
            for (Character symbol : transitions.get(from).keySet()) {
                for (State to : transitions.get(from).get(symbol)) {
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
                Set<State> nextStates = getNextStates(state, symbol);
                if (nextStates.isEmpty()) {
                    sb.append("-\t");
                } else {
                    sb.append("{");
                    sb.append(nextStates.stream()
                            .map(State::getName)
                            .reduce((a, b) -> a + "," + b)
                            .orElse(""));
                    sb.append("}\t");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
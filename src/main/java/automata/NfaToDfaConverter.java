package automata;

import java.util.*;

/**
 * Converts NFA to DFA using subset construction algorithm
 */
public class NfaToDfaConverter {
    
    /**
     * Convert NFA to DFA using subset construction
     */
    public static DFA convert(NFA nfa) {
        Set<Character> alphabet = nfa.getAlphabet();
        
        // Map from subset of NFA states to DFA state
        Map<Set<State>, State> subsetToState = new HashMap<>();
        Map<State, Set<State>> stateToSubset = new HashMap<>();
        
        // DFA components
        Set<State> dfaStates = new HashSet<>();
        Set<State> dfaFinalStates = new HashSet<>();
        Map<State, Map<Character, State>> dfaTransitions = new HashMap<>();
        
        // Start with the initial subset containing only the start state
        Set<State> startSubset = new HashSet<>();
        startSubset.add(nfa.getStartState());
        
        Queue<Set<State>> unprocessed = new LinkedList<>();
        Set<Set<State>> processed = new HashSet<>();
        
        unprocessed.add(startSubset);
        
        while (!unprocessed.isEmpty()) {
            Set<State> currentSubset = unprocessed.poll();
            if (processed.contains(currentSubset)) continue;
            processed.add(currentSubset);
            
            // Create DFA state for this subset
            String stateName = createStateName(currentSubset);
            boolean isFinal = currentSubset.stream().anyMatch(s -> nfa.getFinalStates().contains(s));
            State dfaState = new State(stateName, isFinal);
            
            subsetToState.put(currentSubset, dfaState);
            stateToSubset.put(dfaState, currentSubset);
            dfaStates.add(dfaState);
            
            if (isFinal) {
                dfaFinalStates.add(dfaState);
            }
            
            // Process transitions for each symbol
            Map<Character, State> stateTransitions = new HashMap<>();
            for (char symbol : alphabet) {
                Set<State> nextSubset = new HashSet<>();
                
                // Collect all states reachable on this symbol
                for (State nfaState : currentSubset) {
                    nextSubset.addAll(nfa.getNextStates(nfaState, symbol));
                }
                
                if (!nextSubset.isEmpty()) {
                    // Check if we've seen this subset before
                    State targetDfaState = subsetToState.get(nextSubset);
                    if (targetDfaState == null) {
                        // New subset, add to unprocessed
                        unprocessed.add(nextSubset);
                        
                        // Create temporary state name for transition
                        String targetStateName = createStateName(nextSubset);
                        boolean targetIsFinal = nextSubset.stream().anyMatch(s -> nfa.getFinalStates().contains(s));
                        targetDfaState = new State(targetStateName, targetIsFinal);
                        subsetToState.put(nextSubset, targetDfaState);
                        stateToSubset.put(targetDfaState, nextSubset);
                    }
                    
                    stateTransitions.put(symbol, targetDfaState);
                }
            }
            
            dfaTransitions.put(dfaState, stateTransitions);
        }
        
        State dfaStartState = subsetToState.get(startSubset);
        return new DFA(dfaStates, alphabet, dfaStartState, dfaFinalStates, dfaTransitions);
    }
    
    /**
     * Create a readable state name from a subset of NFA states
     */
    private static String createStateName(Set<State> subset) {
        if (subset.isEmpty()) return "∅";
        
        List<String> names = new ArrayList<>();
        for (State state : subset) {
            names.add(state.getName());
        }
        Collections.sort(names);
        return "{" + String.join(",", names) + "}";
    }
}
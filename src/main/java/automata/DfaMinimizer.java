package automata;

import java.util.*;

/**
 * Minimizes DFA using partition refinement algorithm
 */
public class DfaMinimizer {
    
    /**
     * Minimize DFA using partition refinement
     */
    public static DFA minimize(DFA dfa) {
        Set<State> states = dfa.getStates();
        Set<Character> alphabet = dfa.getAlphabet();
        
        // Initial partition: final states vs non-final states
        Set<Set<State>> partitions = new HashSet<>();
        Set<State> finalStates = new HashSet<>();
        Set<State> nonFinalStates = new HashSet<>();
        
        for (State state : states) {
            if (dfa.getFinalStates().contains(state)) {
                finalStates.add(state);
            } else {
                nonFinalStates.add(state);
            }
        }
        
        if (!finalStates.isEmpty()) partitions.add(finalStates);
        if (!nonFinalStates.isEmpty()) partitions.add(nonFinalStates);
        
        // Refine partitions until no more refinement is possible
        boolean changed = true;
        while (changed) {
            changed = false;
            Set<Set<State>> newPartitions = new HashSet<>();
            
            for (Set<State> partition : partitions) {
                Map<String, Set<State>> refined = refinePartition(partition, partitions, dfa, alphabet);
                if (refined.size() > 1) {
                    changed = true;
                }
                newPartitions.addAll(refined.values());
            }
            
            partitions = newPartitions;
        }
        
        // Build minimized DFA
        return buildMinimizedDFA(dfa, partitions);
    }
    
    /**
     * Refine a partition based on transition behavior
     */
    private static Map<String, Set<State>> refinePartition(Set<State> partition, 
                                                          Set<Set<State>> allPartitions,
                                                          DFA dfa, Set<Character> alphabet) {
        Map<String, Set<State>> refined = new HashMap<>();
        
        for (State state : partition) {
            String signature = getTransitionSignature(state, allPartitions, dfa, alphabet);
            refined.computeIfAbsent(signature, k -> new HashSet<>()).add(state);
        }
        
        return refined;
    }
    
    /**
     * Get transition signature for a state (which partitions it transitions to)
     */
    private static String getTransitionSignature(State state, Set<Set<State>> partitions,
                                               DFA dfa, Set<Character> alphabet) {
        StringBuilder signature = new StringBuilder();
        
        for (char symbol : alphabet) {
            State nextState = dfa.getNextState(state, symbol);
            int partitionIndex = findPartitionIndex(nextState, partitions);
            signature.append(symbol).append(":").append(partitionIndex).append(";");
        }
        
        return signature.toString();
    }
    
    /**
     * Find which partition a state belongs to
     */
    private static int findPartitionIndex(State state, Set<Set<State>> partitions) {
        if (state == null) return -1;
        
        int index = 0;
        for (Set<State> partition : partitions) {
            if (partition.contains(state)) {
                return index;
            }
            index++;
        }
        return -1;
    }
    
    /**
     * Build the minimized DFA from partitions
     */
    private static DFA buildMinimizedDFA(DFA originalDfa, Set<Set<State>> partitions) {
        // Map each partition to a new state
        Map<Set<State>, State> partitionToState = new HashMap<>();
        Set<State> minStates = new HashSet<>();
        Set<State> minFinalStates = new HashSet<>();
        State minStartState = null;
        
        int stateCounter = 0;
        for (Set<State> partition : partitions) {
            // Use the lexicographically first state name as representative
            String stateName = partition.stream()
                    .map(State::getName)
                    .min(String::compareTo)
                    .orElse("q" + stateCounter++);
            
            boolean isFinal = partition.stream().anyMatch(s -> originalDfa.getFinalStates().contains(s));
            State newState = new State(stateName, isFinal);
            
            partitionToState.put(partition, newState);
            minStates.add(newState);
            
            if (isFinal) {
                minFinalStates.add(newState);
            }
            
            if (partition.contains(originalDfa.getStartState())) {
                minStartState = newState;
            }
        }
        
        // Build transitions
        Map<State, Map<Character, State>> minTransitions = new HashMap<>();
        
        for (Set<State> partition : partitions) {
            State fromState = partitionToState.get(partition);
            Map<Character, State> stateTransitions = new HashMap<>();
            
            // Use any representative state from the partition to determine transitions
            State representative = partition.iterator().next();
            
            for (char symbol : originalDfa.getAlphabet()) {
                State originalNext = originalDfa.getNextState(representative, symbol);
                if (originalNext != null) {
                    // Find which partition the next state belongs to
                    for (Set<State> targetPartition : partitions) {
                        if (targetPartition.contains(originalNext)) {
                            State targetState = partitionToState.get(targetPartition);
                            stateTransitions.put(symbol, targetState);
                            break;
                        }
                    }
                }
            }
            
            minTransitions.put(fromState, stateTransitions);
        }
        
        return new DFA(minStates, originalDfa.getAlphabet(), minStartState, minFinalStates, minTransitions);
    }
}
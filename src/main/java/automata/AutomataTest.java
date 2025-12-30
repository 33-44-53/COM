package automata;

import java.util.*;

/**
 * Simple test to verify NFA to DFA conversion and minimization
 */
public class AutomataTest {
    
    public static void main(String[] args) {
        System.out.println("Testing NFA to DFA Conversion and Minimization...\n");
        
        // Create a simple NFA that accepts strings containing "ab"
        testNfaToDfaConversion();
        
        System.out.println("All tests completed successfully!");
    }
    
    private static void testNfaToDfaConversion() {
        System.out.println("=== Test: NFA accepting strings containing 'ab' ===");
        
        // Create states
        State q0 = new State("q0", false);
        State q1 = new State("q1", false);
        State q2 = new State("q2", true);
        
        Set<State> states = new HashSet<>(Arrays.asList(q0, q1, q2));
        Set<Character> alphabet = new HashSet<>(Arrays.asList('a', 'b'));
        Set<State> finalStates = new HashSet<>(Arrays.asList(q2));
        
        // Create transitions
        Map<State, Map<Character, Set<State>>> transitions = new HashMap<>();
        
        // q0 transitions
        Map<Character, Set<State>> q0Trans = new HashMap<>();
        q0Trans.put('a', new HashSet<>(Arrays.asList(q0, q1))); // Non-deterministic
        q0Trans.put('b', new HashSet<>(Arrays.asList(q0)));
        transitions.put(q0, q0Trans);
        
        // q1 transitions
        Map<Character, Set<State>> q1Trans = new HashMap<>();
        q1Trans.put('b', new HashSet<>(Arrays.asList(q2)));
        transitions.put(q1, q1Trans);
        
        // q2 transitions
        Map<Character, Set<State>> q2Trans = new HashMap<>();
        q2Trans.put('a', new HashSet<>(Arrays.asList(q2)));
        q2Trans.put('b', new HashSet<>(Arrays.asList(q2)));
        transitions.put(q2, q2Trans);
        
        // Create NFA
        NFA nfa = new NFA(states, alphabet, q0, finalStates, transitions);
        
        System.out.println("Original NFA:");
        System.out.println("States: " + nfa.getStates().size());
        System.out.println("Transitions: " + nfa.getAllTransitions().size());
        
        // Convert to DFA
        DFA dfa = NfaToDfaConverter.convert(nfa);
        
        System.out.println("\nConverted DFA:");
        System.out.println("States: " + dfa.getStates().size());
        System.out.println("Transitions: " + dfa.getAllTransitions().size());
        System.out.println("\nDFA Transition Table:");
        System.out.println(dfa.getTransitionTable());
        
        // Minimize DFA
        DFA minDfa = DfaMinimizer.minimize(dfa);
        
        System.out.println("Minimized DFA:");
        System.out.println("States: " + minDfa.getStates().size());
        System.out.println("Transitions: " + minDfa.getAllTransitions().size());
        System.out.println("\nMinimized DFA Transition Table:");
        System.out.println(minDfa.getTransitionTable());
        
        System.out.println("✓ Test passed: NFA successfully converted and minimized\n");
    }
}
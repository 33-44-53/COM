# NFA to DFA Converter with Minimization

A complete Java application that converts Non-Deterministic Finite Automata (NFA) to Deterministic Finite Automata (DFA) and then minimizes the DFA, with graphical visualization.

## Features

- **NFA Input**: Intuitive GUI for specifying NFA components
- **NFA → DFA Conversion**: Implements subset construction algorithm
- **DFA Minimization**: Uses partition refinement algorithm
- **Graphical Visualization**: Custom-drawn automata graphs showing states, transitions, and self-loops
- **Transition Tables**: Display DFA and minimized DFA transition tables

## How to Run

### Option 1: Using the batch file (Windows)
1. Double-click `run.bat`
2. The application will compile and launch automatically

### Option 2: Manual compilation
1. Create a `bin` directory: `mkdir bin`
2. Compile: `javac -d bin -sourcepath src\main\java src\main\java\automata\*.java`
3. Run: `java -cp bin automata.MainUI`

### Option 3: Using IDE (NetBeans/IntelliJ)
1. Import the project
2. Set `src/main/java` as source folder
3. Run `MainUI.java`

## Usage

1. **Input NFA Components**:
   - **States**: Comma-separated list (e.g., `q0,q1,q2`)
   - **Alphabet**: Comma-separated symbols (e.g., `a,b`)
   - **Start State**: Single state name (e.g., `q0`)
   - **Final States**: Comma-separated list (e.g., `q2`)
   - **Transitions**: One per line in format `from,symbol,to` (e.g., `q0,a,q1`)

2. **Click Convert**: The application will:
   - Convert NFA to DFA using subset construction
   - Minimize the DFA using partition refinement
   - Display all three automata graphically
   - Show transition tables for DFA and minimized DFA

3. **View Results**:
   - Three graph panels showing NFA, DFA, and minimized DFA
   - Transition tables at the bottom
   - States are circles (double circles for final states)
   - Start state has an incoming arrow
   - Self-loops are drawn as curved arrows above states

## Algorithm Explanations

### Subset Construction (NFA → DFA)
The algorithm converts an NFA to an equivalent DFA by:

1. **Initial State**: Start with a DFA state containing only the NFA start state
2. **State Construction**: For each unprocessed DFA state (which represents a set of NFA states):
   - For each alphabet symbol, find all NFA states reachable from any state in the current set
   - Create a new DFA state for this reachable set (if not already created)
   - Add a transition from current DFA state to the new DFA state
3. **Final States**: A DFA state is final if it contains any NFA final state
4. **Termination**: Continue until no new DFA states are created

**Key Features**:
- Handles multiple transitions on the same symbol
- Manages non-deterministic transitions correctly
- Uses canonical naming for DFA states (e.g., `{q0,q1}`)

### DFA Minimization (Partition Refinement)
The algorithm minimizes a DFA by merging equivalent states:

1. **Initial Partition**: Separate final states from non-final states
2. **Refinement**: For each partition, check if states have the same transition behavior:
   - Two states are equivalent if they transition to states in the same partitions for all symbols
   - Split partitions when states have different transition signatures
3. **Iteration**: Repeat refinement until no more splits occur
4. **Construction**: Build minimized DFA where each partition becomes a single state

**Key Features**:
- Correctly identifies equivalent states
- Preserves language acceptance
- Produces minimal DFA with fewest states

## Example

**Input NFA**:
- States: `q0,q1,q2`
- Alphabet: `a,b`
- Start: `q0`
- Final: `q2`
- Transitions:
  ```
  q0,a,q0
  q0,a,q1
  q0,b,q0
  q1,b,q2
  q2,a,q2
  q2,b,q2
  ```

This NFA accepts strings that contain the substring "ab".

## Architecture

- **State.java**: Represents automaton states
- **Transition.java**: Represents state transitions
- **NFA.java**: NFA data structure and operations
- **DFA.java**: DFA data structure and operations
- **NfaToDfaConverter.java**: Subset construction implementation
- **DfaMinimizer.java**: Partition refinement implementation
- **GraphPanel.java**: Custom graphics for automata visualization
- **MainUI.java**: Swing-based user interface

## Requirements

- Java 8 or higher
- No external dependencies (uses only Java standard library)

## Supported Features

- Multiple transitions between same states
- Self-loops on states
- Parallel transitions with merged labels
- Automatic graph layout
- Input validation with clear error messages
- Reset/Clear functionality

The application handles complex NFAs with multiple non-deterministic transitions and produces clean, readable visualizations of all three automata stages.
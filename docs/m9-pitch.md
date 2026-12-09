1. Group
Name: Johnny Santamaria; CJ; Daniela; Gev
Github Username: johnny603; gverango; daalbertof; CJDC64

2. The idea
An adaptive chess opponent that dynamically adjusts its playing strength based on 
the player's performance, using multiple AI strategies and a difficulty progression system.

3. Why it's interesting
Explore how different AI algorithms make chess decisions, how heuristic 
evaluation influences decision-making, and how software interfaces 
allow multiple AI strategies to work with the same chess engine.

4. Base Goal
- Human versus computer gameplay in Swing.
- Random and Greedy AI implementations.
- Three difficulty states.
- A difficulty meter that responds to the current board's material evaluation.
- Legal AI moves and correct game termination.

5. Stretch Goal
Implement Minimax with configurable search depth and integrate it as the strongest AI difficulty.
Optionally introduce alpha-beta pruning.

6. How you'll know it works
   Component	Verification
   Random AI	Repeatedly selects legal moves
   Greedy AI	Selects favorable captures in predefined positions
   Difficulty manager	Correctly changes difficulty at defined evaluation thresholds
   Swing integration	Human can complete turns against AI
   Minimax	Finds a known forced mate or favorable tactical move
   Regression	All 83 M8 tests and perft tests remain green

7. What it breaks
The current architecture primarily receives moves through human interaction with the view.

Our feature introduces an independent computer-controlled player that must generate legal moves, evaluate positions, and interact with the existing game controller.

Expected classes affected include:
- GameController
- Game
- MoveGenerator
- New ComputerPlayer interface
- New AI implementations
- New DifficultyManager
- Swing view
Prefer keeping the existing engine classes unchanged wherever possible.

8. Risk
- AI search may become computationally expensive.
- Greedy evaluation may produce strategically poor decisions.
- Difficulty adjustments may be too sensitive to temporary material advantages.
- Integrating asynchronous AI computation with Swing could introduce UI responsiveness issues.
If Minimax cannot be completed, demonstrate the Random and Greedy implementations and document the limitations.

9. Seperation of tasks
   Member	Implementation	Individual documentation
   Johnny	Architecture and controller integration	Interface and dependency inversion decisions
   CJ	Random AI	Random selection and legal move handling
   Daniela	Greedy AI and evaluation	Heuristic evaluation decisions
   Gev	Difficulty manager	Difficulty thresholds and progression
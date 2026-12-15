## 1. Group
   Name: Johnny Santamaria; CJ; Daniela; Gev
   Github Username: johnny603; gverango; daalbertof; CJDC64
## 2. What we did
   - Implemented an adaptive chess opponent that dynamically adjusts its playing strength based on the player's performance, using multiple AI strategies and a difficulty progression system.
   - Integrated Random and Greedy AI implementations with three difficulty states.
   - Added a difficulty meter that responds to the current board's material evaluation.
   - Ensured legal AI moves and correct game termination.
   - Implemented Minimax with configurable search depth as the strongest AI difficulty.
## 3. The check
   - All existing tests pass without modification.
   - New functionality is verified through gameplay and specific scenarios for each AI strategy.
## 4. What doesnt work
   - AI does not work with the console view, emoji and probably some of the others too only with the Swing view.



## Each Member's contribution
- Johnny Santamaria
  1. etc


- Daniela Alberto
  1. **Tools:** Copilot 5.6
    2. **What it broke:** Before m9 this project was designed to have two players, 
  3. **Requests:** I had trouble understanding what the files that my teammate Johnny added, so using Copilot I asked it to explain the files and how they worked together. I also asked it to explain the UML and sequence diagrams in DECISIONS.md. And basically asked for a full explanation on how everything worked and how to go from there
  4. **Review:** I added some of the tests that were missing for the Greedy AI and BoardEvaluator. I also reviewed the code that my teammates added and made sure it was working correctly and that it was following the UML and sequence diagrams in DECISIONS.md.

- Christopher John Dela Cruz — CJDC64
Responsibility: Random AI and legal move handling

1. Tools
I used ChatGPT-6 Astra Light to review the code as well as add the unit tests to ensure that
the random AI and legal move handling works as expected.
I used IntelliJ IDEA, JUnit 5, Maven, and Git for editing, testing, and version control.
2. What it broke
My testing assumed that passing the existing engine tests was enough to verify Random AI in long
games. I added ../csc413/chess/view/RandomAITest.java without changing any existing code.
The multi-game test at line 36 revealed the pawn capture/promotion bug that caused the off-board
error. I kept that test disabled and documented the blocker in the code because AGENTS.md states
not to change existing code.
3. Requests
-> Generate Unit Tests for Random AI and Legal Move Handling
   - *See RandomAITest.java for the unit tests I added.*
-> Review the code and the game logic for this project. Follow the AGENTS.md guidelines and do not change any existing code.
4. Review
**Legal move selection**
File: `src/test/java/edu/sfsu/csc413/chess/view/RandomAITest.java:16`
The test checks 1000 selections from the starting position's legal move list. It passed the Maven
test suite with no failures or errors. I kept a fixed seed to check one sequence of moves
to ensure that the random AI is selecting legal moves.

**Game state preservation**
File: `src/test/java/edu/sfsu/csc413/chess/view/RandomAITest.java:63`
The test checks that the game state is preserved, board rights, special moves rights, history,
current turn, and legal moves, then they are compared after chooseMove() is called.
The test passed the Maven test suite with no failures or errors.

**Overall result**
Running the tests netted: 106 passed, 1 skipped, zero failures or errors.
The multi-game tests are still disabled because of the capture/promotion bug.
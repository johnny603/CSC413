## Christopher John Dela Cruz — CJDC64
Responsibility: Random AI and legal move handling

### 5. Tools
I used ChatGPT-6 Astra Light to review the code as well as add the unit tests to ensure that
the random AI and legal move handling works as expected.
I used IntelliJ IDEA, JUnit 5, Maven, and Git for editing, testing, and version control.

### 6. What it broke
My testing assumed that passing the existing engine tests was enough to verify Random AI in long
games. I added ../csc413/chess/view/RandomAITest.java without changing any existing code.
The multi-game test at line 36 revealed the pawn capture/promotion bug that caused the off-board
error. I kept that test disabled and documented the blocker in the code because AGENTS.md states
not to change existing code.

### 7. Requests
Generate Unit Tests for Random AI and Legal Move Handling
- *See RandomAITest.java for the unit tests I added.*

Review the code and the game logic for this project. Follow the AGENTS.md guidelines and do not
change any existing code.

### 8. Review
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
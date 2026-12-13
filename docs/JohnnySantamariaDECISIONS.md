**File:** JohnnySantamariaDECISIONS.md
**Course:** CSC 413 Software Development
**Milestone:** M9 · Weeks 15–17, the last milestone
**Objectives advanced:** 2 (interfaces, dependency inversion), 7 (test, debug, and maintain a medium-sized system), 8 (use professional tools)
**Assigned:** Wednesday, December 2
**Pitch due:** Thursday, December 3, 11:59 PM
**Demo and defense:** Wednesday, December 9, in class
**Due:** Monday, December 14, 11:59 PM

# Tools
- Copilot model GPT-6 Luna

### The Agent Chat
- Worktree ready~/copilot-worktrees/CSC413/johnny603-fuzzy-waddle
Copilot Fusion selected GPT-6 Luna because it was the best choice out of the models available in your plan.
## You said: Implement the user's requested adaptive computer opponent for johnny603/CSC413. The user wrote: "So this is a chess game built with…
Implement the user's requested adaptive computer opponent for johnny603/CSC413. The user wrote:
"So this is a chess game built with MVC
Your goal is to extend the chess engine to make an adaptive chess opponent that dynamically adjusts its playing strength based on the player's performance, using multiple AI strategies and a difficulty progression system.
## Goal:
- Human versus computer gameplay in Swing.
- Random and Greedy AI implementations.
- Three difficulty states.
- A difficulty meter that responds to the current board's material evaluation.
- Legal AI moves and correct game termination.
- Implement Minimax with configurable search depth and integrate it as the strongest AI difficulty. Optionally introduce alpha-beta pruning.
## What changes:
- GameController
- Game
- MoveGenerator
- New ComputerPlayer interface
- New AI implementations
- New DifficultyManager
- Swing view; Prefer keeping the existing engine classes unchanged wherever possible.
Follow the UML and sequence given in DECISIONS.md
## How to check:
- Do not write any tests yet
```
./mvnw test` passes, with no test changed or deleted.
- `git diff --stat` lists only new files under `view/` and `Main.java`.
"
Confirmed design guidance: follow the UML and sequence in docs/DECISIONS.md (ComputerPlayer.chooseMove(Game), RandomAI, GreedyAI, MinimaxAI, BoardEvaluator, DifficultyManager.getDifficulty(Game), controller delegates through legal MoveGenerator moves, then applies the AI move and updates the Swing view).
Important scope constraint: do not add, modify, or delete tests. Preserve every existing test. Keep the final diff limited to newly added view/ files plus Main.java; do not modify existing Game/MoveGenerator/engine source files unless there is no way to satisfy the requested behavior within this constraint. Inspect existing APIs first, and if the required features cannot be made correct with this limited diff, stop and report the specific incompatibility rather than violating the diff constraint. The repository description is empty and no root README was present; src/README.md may provide context. Do not make unrelated changes.
Run ./mvnw test in your isolated worktree and report exact outcome. Also verify the final diff stat/path constraint and ensure no tests were changed or deleted. Do not create a pull request.
```
Sent from  CSC 413 Chess M9
Rename branch to "adaptive-chess-opponent"Track chess opponent implementation
### Used 2 tools
## Copilot said: I’ll first map the existing engine APIs and the prescribed UML/sequence, then implement only the allowed new view files and…
I’ll first map the existing engine APIs and the prescribed UML/sequence, then implement only the allowed new view files and `Main.java` and verify the stated constraints.
View AGENTS.md
View DECISIONS.md
Search "**/*.{java,xml}"
Check worktree state and branch
View BoardView.java
View ConsoleView.java
View PlayerAction.java
View GameController.java
View Main.javaView Game.java
View SwingView.java
View MoveGenerator.java
View Board.javaView Move.java
View Position.java
Find project documentation and inspect Java build settings
Mark inspection complete
View README.md
View PieceType.java
View Color.java
View Piece.java
View CastlingRights.java
Search "ComputerPlayer|DifficultyManager|MinimaxAI|class .*AI|Material|Difficulty"
### Check worktree state and branch and 22 other tool calls
## Copilot said: The existing controller can’t be edited under the repository’s view-only rules, but its public handle and game() APIs allow a…
The existing controller can’t be edited under the repository’s view-only rules, but its public `handle` and `game()` APIs allow a dedicated adaptive controller subclass to route both human and AI moves through the existing legal-move path. I’ll keep the engine and tests untouched, put the AI and adaptive Swing additions under `view/`, and add a launcher option in `Main.java`.
Edit 11 files
Edit AdaptiveSwingView.javaMark implementation ready
### Edited ComputerPlayer.java, BoardEvaluator.java, and 9 more files+419-8
## Copilot said: The adaptive player, search/evaluation, difficulty selection, and Swing status meter are in place as new view/ classes. I’m checking the…
The adaptive player, search/evaluation, difficulty selection, and Swing status meter are in place as new `view/` classes. I’m checking the full Maven test suite and the exact changed/untracked paths against the no-test-edit constraint now.
Run required Maven test suiteVerify diff path and test-file constraintsSmoke-test AI legality and adaptive controller flowCheck whitespace and ensure tests remain untouchedEdit 2 filesEdit DifficultyManager.javaRun required suite and smoke-test all AI strategiesEdit Main.javaRun required Maven test suite after launcher changeVerify allowed changed paths and untouched testsMark chess implementation complete
### Run required Maven test suite and 10 other tool calls+12-6
Implemented the adaptive Swing computer opponent. `swing` (also `adaptive`/`computer`) now plays White against an adaptive Black opponent, with RandomAI, GreedyAI, and depth-configurable alpha-beta MinimaxAI; difficulty is selected from material balance and displayed with the evaluation meter. AI moves use the existing controller/legal-move flow, and Undo removes the human/computer move pair. Only Main.java and new files under view/ changed; no tests or engine files changed. `./mvnw test` passed (101 tests), and manual smoke checks confirmed legal moves, search isolation, adaptive difficulty selection, and pair undo. Branch: `johnny603-adaptive-chess-opponent-41b`. No PR created.
19m ago
Open pull requestjohnny603-adaptive-chess-opponent-41b → main
Thought for 10s
Check live branch, remotes, and pending changesSearch "{pull_request_template.md,PULL_REQUEST_TEMPLATE/**,docs/pull_request_template.md,docs/PULL_REQUEST_TEMPLATE/**,.github/pull_request_template.md,.github/PULL_REQUEST_TEMPLATE/**}"
### Check live branch, remotes, and pending changes and 1 other tool call
## Copilot said: The live worktree contains only the adaptive opponent changes, with no existing commits ahead of main; no PR template is…
The live worktree contains only the adaptive opponent changes, with no existing commits ahead of `main`; no PR template is present. I’m committing these changes on the current branch, then I’ll publish the branch and open the requested PR against `main`.
Commit adaptive chess opponent changesPush branch and set upstream
### Commit adaptive chess opponent changes and 1 other tool call
Create pull requestAdd adaptive chess opponent
Committed and pushed the adaptive chess changes, then created the requested pull request. The Maven suite passed with 101 tests; no tests or engine files were changed.

# What it broke
- It challenged if it should edit SwingView or add one
- I would have to be more specific on that

# What it changed
- Added to the swing view, starting from main
- swing now allows options, "computer", and "adaptive"
- Added difficulty, difficulty manager
- Added GameCopy
- Added AI play styles using the computer player interface
- Added an adaptive game controller and swing view
- It did not touch model, factory, or the engine like I asked

# Requests
- defined the main design structure
- defined a main goal
- what is expected to change
- what not to change
- how to test it

# Review
How I reviewed
- Using ./mvnw test
- Playing the swing view
- I found that the swing view has a hardcoded level, which is an issue that needs to be addressed
- need to add testing in /test
- What I could have added is a toggle to the difficulty


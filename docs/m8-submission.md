**File:** m8-submission.md
**Course:** CSC 413 Software Development
**Milestone:** M8
**Objectives advanced:** 7 (test, debug, and maintain a medium-sized system), 8 (use professional tools)
**Assigned:** Monday, November 30
**Due:** Monday, December 7, 11:59 PM

--

### Iteration 0
1. Alone for this milestone
2. Copilot model GPT-6 Luna
3. The engine did not extend and test on FEN and Perft, or had special moves for castling and en passant
4. Did not ask the agent anything yet, but added UML and sequence diagrams in DECISIONS.md
- Also wrote down perft test and perft manually using the given resources
5. I ran the Maven Wrapper test and got 11 errors, as read on the table
6. A bug I traced was regarding the edge cases in the perft depth

--

### Iteration 1
1. Alone
2. Copilot model GPT-6 Luna
3. Prompt used:

## Instruction
Implement castling and en passant requirements by extending the existing chess engine.
Before making changes, inspect the repository, existing architecture, tests, and DECISIONS.md. The UML diagrams, sequence diagrams, and design decisions in DECISIONS.md are the architectural reference for this implementation.
The current test baseline is 87 passing tests, 0 failures, and 0 errors. Preserve that baseline throughout development.
Work incrementally. Do not rewrite existing functionality or introduce unnecessary abstractions.

## Do
Inspect before modifying
Read DECISIONS.md completely.
Inspect Game.java, Move.java, Board.java, MoveGenerator.java, Fen.java, and BoardFactory.java.
Inspect existing tests and understand how moves are generated, applied, and undone.
Confirm actual package declarations and method signatures before using them.
Extend game state
Store four castling rights: white kingside, white queenside, black kingside, and black queenside.
Store the en passant target square.
Keep this historical state in Game, consistent with the documented UML.
Preserve compatibility with existing constructors and callers where possible.
Implement castling
Generate kingside and queenside castling moves.
Verify castling rights, empty intervening squares, and king safety.
Move both the king and rook.
Revoke the appropriate rights when a king or rook moves or a relevant rook is captured.
Implement en passant
Set the target square after a valid two-square pawn advance.
Generate an en passant capture only on the immediately following turn.
Remove the captured pawn from its actual square.
Ensure the move does not leave the moving side's king in check.
Represent and undo special moves
Keep Move as a concrete class unless the existing architecture establishes otherwise.
Use a MoveType enum to distinguish NORMAL, CASTLING, and EN_PASSANT.
Record sufficient previous state in the undo mechanism.
Ensure undoLastMove() restores every affected piece, castling right, en passant target, and side to move.
Implement complete required FEN state
Parse piece placement.
Parse active color.
Parse castling rights.
Parse en passant target.
Halfmove and fullmove fields may be ignored as allowed by the assignment.
Reuse BoardFactory.fromFen() for piece placement rather than duplicating its parser.
Maintain integration
Ensure console and Swing interfaces can execute and display both special moves.
Keep Perft compatible with the complete game state.
Add focused tests for special moves, FEN state, and undo behavior.

## Don't
Do not redesign the chess engine or replace its architecture.
Do not move existing classes to different packages without a demonstrated necessity.
Do not move Game from its existing package.
Do not make Move abstract just to represent special moves.
Do not put castling rights or en passant history exclusively in Board.
Do not duplicate FEN piece-placement parsing already handled by BoardFactory.
Do not bypass king-safety validation.
Do not implement special-move behavior only in the UI or controller.
Do not break existing public APIs or remove existing functionality without justification.
Do not rewrite unrelated classes, views, controllers, or tests.
Do not change existing tests simply to make failing implementation pass.
Do not hardcode invented Kiwipete or Position 3 FEN strings.
Do not add unnecessary dependencies, frameworks, or abstractions.
Do not commit, tag, or push changes unless explicitly instructed.

## Check your work
After each meaningful implementation stage:
Run the relevant focused tests.
Run the complete suite:
./mvnw clean test
Confirm the original tests remain passing.
Add tests for:
Both sides castling kingside and queenside.
Castling prohibited when rights are revoked.
Castling prohibited through or into attacked squares.
Castling prohibited when intervening squares are occupied.
Castling rights revoked when the king or relevant rook moves.
Castling rights revoked when a relevant rook is captured.
En passant availability after a two-square pawn advance.
En passant expiration after the next move.
En passant removing the correct pawn.
En passant exposing the king to check and therefore being rejected.
Undo restoring all special-move state.
FEN loading of castling rights and en passant targets.
Verify Perft leaves the entire Game state unchanged after counting.
Review git diff and check for unrelated modifications.
Do not claim a feature is complete merely because the project compiles. Report actual test results.

## Stop and ask
Stop implementation and ask for clarification if:
DECISIONS.md conflicts with the requested implementation.
The existing architecture cannot support the documented design without a significant redesign.
A required method or class has a different API than expected.
A change would require moving or replacing existing classes.
The assignment's expected FEN strings or special-move behavior are unavailable or ambiguous.
Existing tests fail for reasons unrelated to the changes and the cause is unclear.
You discover that undo cannot reliably restore the complete game state without a larger architectural decision.
Before stopping, explain the conflict, identify the affected files, and propose the smallest reasonable options.

4. I checked by inspecting verifying the design through the UML and sequence diagram as well as checking scope to see what has changed. I also tested by compiling and running test cases with the views I made in m7.

--
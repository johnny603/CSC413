### CJ — Random AI and legal move handling

Author: Christopher John Dela Cruz (CJDC64)

**Context:**
I worked on the random AI verification and legal-move handling. Johnny has already implemented
the main game logic, so I focused on reviewing the implementation and made sure that it works
with the random AI. I also added some unit tests with ChatGPT to verify that the random AI
is working correctly and that the legal-move handling is working. There were already tests for
the game, so the tests I added were mainly for the random AI and legal-move handling.
Running the tests netted: 106 passed, 1 skipped, zero failures or errors.

**Options:**
I first tried to manually play the games but those took too long, so I asked ChatGPT
to generate some unit tests for the random AI and legal-move handling. The tests were
automated to see the outcomes of certain situations.

**Decision:**
1. Use automated tests with fixed random seeds.
   This lets me repeat the same sequence of selections when trying to find an error.
2. Keep the existing Random AI implementation.
   The Random AI takes moves from game.legalMoves() so that it does not make illegal moves.
   This makes it so that the engine does the checking for legal moves and the Random AI
   does not have to keep finding for what moves are legal.
3. Keep the failing multi-game test disabled and document the blocker.
   There was an issue with the pawn trying to capture a piece on a promotion square,
   where the pawn does not promote. There was a restriction to not change the existing
   game logic, so I decided to keep the test disabled and document the blocker.

**How I would know it is wrong:**
1. If the Random AI makes a move outside game.legalMoves(), then it is wrong.
2. If choosing a move changes state of the game, board, or history, then it is wrong.
3. If the Random AI does not throw an exception when there are no legal moves, then it is wrong.
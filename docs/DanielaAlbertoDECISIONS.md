## Daniela — Greedy AI and material evaluation

### Context (What I did)

The computer opponent needs to choose a legal move based on the current board. The Greedy AI should make an immediate decision without searching several moves ahead. The existing engine already generates legal moves, but it did not have a simple material-based evaluation for comparing the resulting positions.

### Options

1. Choose a legal move randomly.
2. Compare moves using only material values after each move.
3. Use a more advanced positional evaluation involving piece safety, mobility, and board position.
4. Use Minimax to search future moves.

### Decision

I used immediate material evaluation for the Greedy AI. `BoardEvaluator` assigns values to the pieces and calculates the material balance from White’s perspective. `GreedyAI` copies the game, plays each legal move on the copy, evaluates the result, and chooses the move with the best score for the current player. If multiple moves have the same score, it chooses randomly among them.

This keeps the Greedy AI simple, preserves the existing game state, and allows it to prefer favorable captures. Minimax is reserved for the stronger difficulty level.

### How I would know this decision is wrong

The decision would be wrong if the AI returned an illegal move, failed to choose a clearly favorable capture, evaluated Black’s position from the wrong perspective, or changed the original game while examining possible moves. The tests in `BoardEvaluatorTest` and `GreedyAITest` check these behaviors.
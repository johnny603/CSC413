### M9 proposed UML
```mermaid
classDiagram
class ComputerPlayer {
<<interface>>
+chooseMove(Game) Move
}

    class RandomAI {
        +chooseMove(Game) Move
    }

    class GreedyAI {
        +chooseMove(Game) Move
    }

    class MinimaxAI {
        +chooseMove(Game) Move
    }

    class BoardEvaluator {
        +evaluate(Game) int
    }

    class DifficultyManager {
        +getDifficulty(Game) Difficulty
    }

    class GameController
    class Game
    class MoveGenerator

    ComputerPlayer <|.. RandomAI
    ComputerPlayer <|.. GreedyAI
    ComputerPlayer <|.. MinimaxAI
    GreedyAI --> BoardEvaluator
    MinimaxAI --> BoardEvaluator
    GameController --> ComputerPlayer
    GameController --> DifficultyManager
    DifficultyManager --> BoardEvaluator
    ComputerPlayer --> MoveGenerator
```

### M9 proposed sequence
```mermaid
sequenceDiagram
    actor Human
    participant Controller as GameController
    participant Difficulty as DifficultyManager
    participant AI as ComputerPlayer
    participant Generator as MoveGenerator
    participant Game

    Human->>Controller: Submit human move
    Controller->>Game: Apply legal move
    Controller->>Difficulty: Determine difficulty
    Difficulty-->>Controller: Selected AI strategy
    Controller->>AI: chooseMove(game)
    AI->>Generator: Generate legal moves
    Generator-->>AI: Legal moves
    AI-->>Controller: Selected move
    Controller->>Game: Apply AI move
    Controller->>Controller: Update view
```

### Class diagram for castling and en passant, proved by perft

```mermaid
classDiagram
class Game {
-Board board
-Color sideToMove
-List~Move~ history
-CastlingRights castlingRights
-Position enPassantTarget
-Deque~UndoState~ undoHistory
+board() Board
+sideToMove() Color
+castlingRights() CastlingRights
+enPassantTarget() Optional~Position~
+legalMoves() List~Move~
+play(Move) void
+undoLastMove() Optional~Move~
}

    class CastlingRights {
        -boolean whiteKingside
        -boolean whiteQueenside
        -boolean blackKingside
        -boolean blackQueenside
        +canCastle(Color, CastleSide) boolean
        +revoke(Color, CastleSide) CastlingRights
        +revokeAll(Color) CastlingRights
    }

    class UndoState {
        +Move move
        +Piece capturedPiece
        +Position capturedPosition
        +CastlingRights previousCastlingRights
        +Position previousEnPassantTarget
        +Color previousSideToMove
    }

    class Move {
        -Position from
        -Position to
        -MoveType type
        +from() Position
        +to() Position
        +type() MoveType
    }

    class MoveType {
        <<enumeration>>
        NORMAL
        CASTLING
        EN_PASSANT
    }

    class Board {
        +pieceAt(Position) Piece
        +place(Position, Piece) void
        +remove(Position) Piece
        +apply(Move) void
        +undo(Move) void
    }

    class MoveGenerator {
        +legalMoves(Game) List~Move~
        +pseudoLegalMoves(Game) List~Move~
        +isInCheck(Board, Color) boolean
        +isAttacked(Board, Position, Color) boolean
    }

    class Fen {
        +load(String) Game
    }

    Game *-- Board
    Game *-- CastlingRights
    Game *-- UndoState
    Game --> Move
    Move --> MoveType
    MoveGenerator ..> Game
    MoveGenerator ..> Move
    Fen ..> Game
    Fen ..> Board
```

### Sequence diagram for castling

```mermaid
sequenceDiagram
    actor Player
    participant Controller
    participant Game
    participant MoveGenerator
    participant Board

    Player->>Controller: Request e1g1
    Controller->>Game: findLegalMove("e1g1")
    Game->>MoveGenerator: legalMoves(game)
    MoveGenerator->>Game: Read castling rights
    MoveGenerator->>Board: Check squares between king and rook
    MoveGenerator->>Board: Check king safety and attacked squares
    MoveGenerator-->>Game: Return legal moves
    Game-->>Controller: Return matching move
    Controller->>Game: play(move)
    Game->>Game: Save UndoState
    Game->>Board: Move king e1 to g1
    Game->>Board: Move rook h1 to f1
    Game->>Game: Revoke White castling rights
    Game->>Game: Clear en passant target
    Game->>Game: Switch active color
    Game-->>Controller: Move completed
    Controller-->>Player: Render updated board
```

### Sequence diagram for en passant
```mermaid
sequenceDiagram
    actor Player
    participant Controller
    participant Game
    participant MoveGenerator
    participant Board

    Player->>Controller: Request e5d6
    Controller->>Game: findLegalMove("e5d6")
    Game->>MoveGenerator: legalMoves(game)
    MoveGenerator->>Game: Read en passant target d6
    MoveGenerator->>Board: Check white pawn at e5
    MoveGenerator->>Board: Check black pawn at d5
    MoveGenerator->>Board: Simulate en passant capture
    MoveGenerator->>MoveGenerator: Check White king safety
    MoveGenerator-->>Game: Return legal moves
    Game-->>Controller: Return matching move
    Controller->>Game: play(move)
    Game->>Game: Save UndoState
    Game->>Board: Remove black pawn at d5
    Game->>Board: Move white pawn e5 to d6
    Game->>Game: Clear en passant target
    Game->>Game: Switch active color
    Game-->>Controller: Move completed
    Controller-->>Player: Render updated board
```

### The three decision answers
1. Castling rights are stored in Game since we are checking the game history and is revoked when a relevant king or rook moves, or when that rook is captured.
2. En passant is checked by the Game since we are using an en passant target square, which is set after a pawn moves two squares and cleared after the next move.
3. Special moves types are in stored in Move Type enum, while UndoState restores the previous game state so undoLastMove() restores everything.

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
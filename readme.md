# Java Chess Game

## Overview

This is a two-player chess game written in Java for a structured programming
course. Players take turns moving pieces on an 8 × 8 chessboard.

## How to play

1. Choose **1** to play against another person or **2** to play against the
   computer. In computer mode, you play White and the computer plays Black.
2. The game starts in the standard chess position with White to move.
3. The board is displayed after each move using Unicode chess symbols, with
   files `a` to `h` and ranks `1` to `8`.
4. Enter a move as a starting square and destination square, for example
   `e2 e4`, or enter only the starting square (`e2`) and then enter the
   destination when prompted.
5. To promote a pawn, add the desired piece after the squares: `e7 e8 q` for a
   queen, `r` for a rook, `b` for a bishop, or `n` for a knight.
6. The game checks movement rules, special moves, blocked paths, and king
   safety. Invalid moves are explained and can be retried by the same player.
7. The capture history below the board shows who captured which piece, its
   color, and the square; en-passant captures are included.
8. Castling is allowed only when neither the king
   nor the participating rook has moved and the king crosses no attacked square.
   The turn changes only after a valid move.
9. The game announces check, checkmate, or stalemate. Enter `draw` to offer a
   draw, `resign` to concede, or `quit` to stop without declaring a winner.

## Implementation scope

The game supports standard piece movement, captures, castling, en passant,
pawn promotion, king safety, checkmate, stalemate, resignation, and agreed draws.
The computer opponent chooses legal moves and favors captures and check.

The code uses a two-dimensional array for the board and simple classes for the
game flow, board, moves, and move validation. It avoids inheritance and
collections to keep the control flow readable.

## Run

With a JDK installed, run these commands from the project directory:

```sh
javac -d out src/*.java
java -cp out Main
```

## Author

**Author:** Ravneet Bajwa  
**Hobby:** Chess

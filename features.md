# Features

1. **Implemented — Display the board:** The board has 8 × 8 squares with
   coordinates `a` to `h` and `1` to `8`.
2. **Implemented — Set up the starting position:** Both players' pieces are
   placed in the standard starting position.
3. **Implemented — Show the current player:** The game shows whose turn it is
   and switches turns only after a valid move.
4. **Implemented — Enter moves by coordinates:** Players enter a starting and
   destination square, for example `e2 e4`.
5. **Implemented — Validate input:** Invalid coordinates, empty starting
   squares, and opposing pieces are rejected without changing the board.
6. **Implemented — Validate piece movement:** Pawns, rooks, bishops, queens,
   knights, and kings follow their standard movement rules. Blocked paths are
   checked for pieces that cannot jump.
7. **Implemented — Make moves and capture:** A valid move updates the board and
   removes a captured opposing piece.
8. **Implemented — Protect the king:** A move that leaves the moving player's
   king in check is rejected.
9. **Implemented — Announce check and checkmate:** The game announces check
   and ends with the opponent as winner when no legal response to check exists.
10. **Implemented — End the game:** `quit` stops the game, `resign` awards the
    win to the opponent, and `draw` offers an agreed draw.
11. **Implemented — Special moves:** The game supports castling when the king
    and rook have not moved and the king does not cross an attacked square,
    en passant on the immediately following move, and promotion to a queen,
    rook, bishop, or knight.
12. **Implemented — Draws:** The game recognizes stalemate and allows the
    opponent to accept or decline a draw offer.
13. **Implemented — Computer opponent:** At the start of a game, players can
    choose to play against the computer as White. The computer selects legal
    moves and favors captures and checks.

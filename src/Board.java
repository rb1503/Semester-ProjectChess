public class Board {
    private static final int SIZE = 8;
    private final char[][] fields;
    private boolean whiteKingMoved;
    private boolean blackKingMoved;
    private boolean whiteQueenRookMoved;
    private boolean whiteKingRookMoved;
    private boolean blackQueenRookMoved;
    private boolean blackKingRookMoved;
    private int enPassantRow;
    private int enPassantColumn;

    public Board() {
        fields = new char[SIZE][SIZE];
        enPassantRow = -1;
        enPassantColumn = -1;
        setStartingPosition();
    }

    private Board(Board board) {
        fields = new char[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                fields[row][column] = board.fields[row][column];
            }
        }
        whiteKingMoved = board.whiteKingMoved;
        blackKingMoved = board.blackKingMoved;
        whiteQueenRookMoved = board.whiteQueenRookMoved;
        whiteKingRookMoved = board.whiteKingRookMoved;
        blackQueenRookMoved = board.blackQueenRookMoved;
        blackKingRookMoved = board.blackKingRookMoved;
        enPassantRow = board.enPassantRow;
        enPassantColumn = board.enPassantColumn;
    }

    public char getPiece(int row, int column) {
        return fields[row][column];
    }

    public Board copy() {
        return new Board(this);
    }

    public boolean canCastle(boolean white, boolean kingSide) {
        if (white) {
            return !whiteKingMoved && (kingSide ? !whiteKingRookMoved : !whiteQueenRookMoved);
        }
        return !blackKingMoved && (kingSide ? !blackKingRookMoved : !blackQueenRookMoved);
    }

    public int getEnPassantRow() {
        return enPassantRow;
    }

    public int getEnPassantColumn() {
        return enPassantColumn;
    }

    public void execute(Move move) {
        int fromRow = move.getFromRow();
        int fromColumn = move.getFromColumn();
        int toRow = move.getToRow();
        int toColumn = move.getToColumn();
        char piece = fields[fromRow][fromColumn];
        char capturedPiece = fields[toRow][toColumn];

        updateCastlingRights(piece, fromRow, fromColumn, capturedPiece, toRow, toColumn);

        if (Character.toLowerCase(piece) == 'p'
                && fromColumn != toColumn
                && capturedPiece == ' '
                && toRow == enPassantRow && toColumn == enPassantColumn) {
            fields[fromRow][toColumn] = ' ';
        }

        fields[toRow][toColumn] = piece;
        fields[fromRow][fromColumn] = ' ';

        if (Character.toLowerCase(piece) == 'k' && Math.abs(toColumn - fromColumn) == 2) {
            int rookFromColumn = toColumn > fromColumn ? 7 : 0;
            int rookToColumn = toColumn > fromColumn ? toColumn - 1 : toColumn + 1;
            fields[toRow][rookToColumn] = fields[toRow][rookFromColumn];
            fields[toRow][rookFromColumn] = ' ';
        }

        char promotionPiece = move.getPromotionPiece();
        if (promotionPiece != ' ') {
            fields[toRow][toColumn] = Character.isUpperCase(piece)
                    ? Character.toUpperCase(promotionPiece) : promotionPiece;
        }

        enPassantRow = -1;
        enPassantColumn = -1;
        if (Character.toLowerCase(piece) == 'p' && Math.abs(toRow - fromRow) == 2) {
            enPassantRow = (fromRow + toRow) / 2;
            enPassantColumn = fromColumn;
        }
    }

    public void print() {
        System.out.println();
        System.out.println("    +---+---+---+---+---+---+---+---+");
        for (int row = 0; row < SIZE; row++) {
            System.out.print(" " + (SIZE - row) + "  |");
            for (int column = 0; column < SIZE; column++) {
                char piece = fields[row][column];
                System.out.print(" " + pieceSymbol(piece) + " |");
            }
            System.out.println();
            System.out.println("    +---+---+---+---+---+---+---+---+");
        }
        System.out.println("      a   b   c   d   e   f   g   h");
        System.out.println("Legende: Weiss = \u2654 \u2655 \u2656 \u2657 \u2658 \u2659"
                + " | Schwarz = \u265A \u265B \u265C \u265D \u265E \u265F | . = leer");
        System.out.println();
    }

    private String pieceSymbol(char piece) {
        if (piece == 'K') return "\u2654";
        if (piece == 'Q') return "\u2655";
        if (piece == 'R') return "\u2656";
        if (piece == 'B') return "\u2657";
        if (piece == 'N') return "\u2658";
        if (piece == 'P') return "\u2659";
        if (piece == 'k') return "\u265A";
        if (piece == 'q') return "\u265B";
        if (piece == 'r') return "\u265C";
        if (piece == 'b') return "\u265D";
        if (piece == 'n') return "\u265E";
        if (piece == 'p') return "\u265F";
        return ".";
    }

    private void setStartingPosition() {
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                fields[row][column] = ' ';
            }
        }

        char[] backRow = {'r', 'n', 'b', 'q', 'k', 'b', 'n', 'r'};
        for (int column = 0; column < SIZE; column++) {
            fields[0][column] = backRow[column];
            fields[1][column] = 'p';
            fields[6][column] = 'P';
            fields[7][column] = Character.toUpperCase(backRow[column]);
        }
    }

    private void updateCastlingRights(
            char piece, int fromRow, int fromColumn, char capturedPiece, int toRow, int toColumn) {
        if (piece == 'K') {
            whiteKingMoved = true;
        } else if (piece == 'k') {
            blackKingMoved = true;
        } else if (piece == 'R') {
            if (fromRow == 7 && fromColumn == 0) {
                whiteQueenRookMoved = true;
            } else if (fromRow == 7 && fromColumn == 7) {
                whiteKingRookMoved = true;
            }
        } else if (piece == 'r') {
            if (fromRow == 0 && fromColumn == 0) {
                blackQueenRookMoved = true;
            } else if (fromRow == 0 && fromColumn == 7) {
                blackKingRookMoved = true;
            }
        }

        if (capturedPiece == 'R') {
            if (toRow == 7 && toColumn == 0) {
                whiteQueenRookMoved = true;
            } else if (toRow == 7 && toColumn == 7) {
                whiteKingRookMoved = true;
            }
        } else if (capturedPiece == 'r') {
            if (toRow == 0 && toColumn == 0) {
                blackQueenRookMoved = true;
            } else if (toRow == 0 && toColumn == 7) {
                blackKingRookMoved = true;
            }
        }
    }
}

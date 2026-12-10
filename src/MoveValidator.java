public class MoveValidator {
    public static String validate(Board board, Move move, boolean whiteToMove) {
        if (!isInsideBoard(move.getFromRow(), move.getFromColumn())
                || !isInsideBoard(move.getToRow(), move.getToColumn())) {
            return "Ein Feld liegt ausserhalb des Bretts.";
        }

        if (move.getFromRow() == move.getToRow()
                && move.getFromColumn() == move.getToColumn()) {
            return "Start- und Zielfeld muessen verschieden sein.";
        }

        char piece = board.getPiece(move.getFromRow(), move.getFromColumn());
        if (piece == ' ') {
            return "Das Startfeld ist leer.";
        }

        if (Character.isUpperCase(piece) != whiteToMove) {
            return "Du kannst nur eine eigene Figur ziehen.";
        }

        boolean isPromotionMove = Character.toLowerCase(piece) == 'p'
                && move.getToRow() == (whiteToMove ? 0 : 7);
        char promotionPiece = move.getPromotionPiece();
        if (isPromotionMove && !isPromotionPiece(promotionPiece)) {
            return "Waehle eine Umwandlungsfigur: q (Dame), r (Turm), b (Laeufer) oder n (Springer).";
        }
        if (!isPromotionMove && promotionPiece != ' ') {
            return "Nur ein Bauer auf der letzten Reihe kann umgewandelt werden.";
        }

        char target = board.getPiece(move.getToRow(), move.getToColumn());
        if (target != ' ' && Character.isUpperCase(target) == whiteToMove) {
            return "Auf dem Zielfeld steht eine eigene Figur.";
        }
        if (Character.toLowerCase(target) == 'k') {
            return "Ein Koenig kann nicht geschlagen werden.";
        }

        if (!isValidPieceMove(board, move, piece, target, whiteToMove)) {
            return "Dieser Zug ist fuer die Figur nicht erlaubt.";
        }

        Board simulatedBoard = board.copy();
        simulatedBoard.execute(move);
        if (isKingInCheck(simulatedBoard, whiteToMove)) {
            return "Dieser Zug wuerde deinen Koenig im Schach stehen lassen.";
        }
        return null;
    }

    public static boolean isKingInCheck(Board board, boolean whiteKing) {
        int kingRow = -1;
        int kingColumn = -1;
        char king = whiteKing ? 'K' : 'k';

        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                if (board.getPiece(row, column) == king) {
                    kingRow = row;
                    kingColumn = column;
                }
            }
        }

        if (kingRow == -1) {
            return true;
        }
        return isSquareAttacked(board, kingRow, kingColumn, !whiteKing);
    }

    public static boolean hasAnyLegalMove(Board board, boolean whiteToMove) {
        for (int fromRow = 0; fromRow < 8; fromRow++) {
            for (int fromColumn = 0; fromColumn < 8; fromColumn++) {
                char piece = board.getPiece(fromRow, fromColumn);
                if (piece == ' ' || Character.isUpperCase(piece) != whiteToMove) {
                    continue;
                }

                for (int toRow = 0; toRow < 8; toRow++) {
                    for (int toColumn = 0; toColumn < 8; toColumn++) {
                        Move move = new Move(fromRow, fromColumn, toRow, toColumn);
                        if (Character.toLowerCase(piece) == 'p'
                                && toRow == (whiteToMove ? 0 : 7)) {
                            move = new Move(fromRow, fromColumn, toRow, toColumn, 'q');
                        }
                        if (validate(board, move, whiteToMove) == null) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static boolean isSquareAttacked(
            Board board, int targetRow, int targetColumn, boolean attackingWhite) {
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                char piece = board.getPiece(row, column);
                if (piece == ' ' || Character.isUpperCase(piece) != attackingWhite) {
                    continue;
                }
                if (attacksSquare(board, row, column, targetRow, targetColumn, piece)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean attacksSquare(
            Board board, int fromRow, int fromColumn, int toRow, int toColumn, char piece) {
        int rowChange = toRow - fromRow;
        int columnChange = toColumn - fromColumn;
        int rowDistance = Math.abs(rowChange);
        int columnDistance = Math.abs(columnChange);
        char pieceType = Character.toLowerCase(piece);

        if (pieceType == 'p') {
            int direction = Character.isUpperCase(piece) ? -1 : 1;
            return rowChange == direction && columnDistance == 1;
        }
        if (pieceType == 'n') {
            return (rowDistance == 2 && columnDistance == 1)
                    || (rowDistance == 1 && columnDistance == 2);
        }
        if (pieceType == 'k') {
            return rowDistance <= 1 && columnDistance <= 1;
        }
        if (pieceType == 'r') {
            return (rowChange == 0 || columnChange == 0)
                    && isPathClear(board, new Move(fromRow, fromColumn, toRow, toColumn));
        }
        if (pieceType == 'b') {
            return rowDistance == columnDistance
                    && isPathClear(board, new Move(fromRow, fromColumn, toRow, toColumn));
        }
        if (pieceType == 'q') {
            boolean straightMove = rowChange == 0 || columnChange == 0;
            boolean diagonalMove = rowDistance == columnDistance;
            return (straightMove || diagonalMove)
                    && isPathClear(board, new Move(fromRow, fromColumn, toRow, toColumn));
        }
        return false;
    }

    private static boolean isValidPieceMove(
            Board board, Move move, char piece, char target, boolean whiteToMove) {
        int rowChange = move.getToRow() - move.getFromRow();
        int columnChange = move.getToColumn() - move.getFromColumn();
        int rowDistance = Math.abs(rowChange);
        int columnDistance = Math.abs(columnChange);
        char pieceType = Character.toLowerCase(piece);

        if (pieceType == 'p') {
            return isValidPawnMove(board, move, target, whiteToMove, rowChange, columnChange);
        }
        if (pieceType == 'n') {
            return (rowDistance == 2 && columnDistance == 1)
                    || (rowDistance == 1 && columnDistance == 2);
        }
        if (pieceType == 'r') {
            return (rowChange == 0 || columnChange == 0)
                    && isPathClear(board, move);
        }
        if (pieceType == 'b') {
            return rowDistance == columnDistance && isPathClear(board, move);
        }
        if (pieceType == 'q') {
            boolean straightMove = rowChange == 0 || columnChange == 0;
            boolean diagonalMove = rowDistance == columnDistance;
            return (straightMove || diagonalMove) && isPathClear(board, move);
        }
        if (pieceType == 'k') {
            if (rowChange == 0 && columnDistance == 2) {
                return isValidCastle(board, move, whiteToMove);
            }
            return rowDistance <= 1 && columnDistance <= 1;
        }
        return false;
    }

    private static boolean isValidPawnMove(
            Board board, Move move, char target, boolean whiteToMove,
            int rowChange, int columnChange) {
        int direction = whiteToMove ? -1 : 1;
        int startingRow = whiteToMove ? 6 : 1;

        if (columnChange == 0 && target == ' ') {
            if (rowChange == direction) {
                return true;
            }
            if (move.getFromRow() == startingRow
                    && rowChange == 2 * direction
                    && board.getPiece(move.getFromRow() + direction, move.getFromColumn()) == ' ') {
                return true;
            }
        }

        if (Math.abs(columnChange) == 1
                && rowChange == direction
                && target != ' '
                && Character.isUpperCase(target) != whiteToMove) {
            return true;
        }

        int enPassantRow = board.getEnPassantRow();
        int enPassantColumn = board.getEnPassantColumn();
        int capturedPawnRow = move.getToRow() - direction;
        return Math.abs(columnChange) == 1
                && rowChange == direction
                && target == ' '
                && move.getToRow() == enPassantRow
                && move.getToColumn() == enPassantColumn
                && board.getPiece(capturedPawnRow, move.getToColumn())
                == (whiteToMove ? 'p' : 'P');
    }

    private static boolean isValidCastle(Board board, Move move, boolean whiteToMove) {
        int row = whiteToMove ? 7 : 0;
        int fromColumn = move.getFromColumn();
        int toColumn = move.getToColumn();
        boolean kingSide = toColumn > fromColumn;
        int rookColumn = kingSide ? 7 : 0;
        char rook = whiteToMove ? 'R' : 'r';

        if (move.getFromRow() != row || fromColumn != 4
                || move.getToRow() != row
                || !board.canCastle(whiteToMove, kingSide)
                || board.getPiece(row, rookColumn) != rook) {
            return false;
        }

        int firstEmptyColumn = kingSide ? 5 : 1;
        int lastEmptyColumn = kingSide ? 6 : 3;
        for (int column = firstEmptyColumn; column <= lastEmptyColumn; column++) {
            if (board.getPiece(row, column) != ' ') {
                return false;
            }
        }

        Board transitBoard = board.copy();
        transitBoard.execute(new Move(row, 4, row, kingSide ? 5 : 3));
        if (isKingInCheck(board, whiteToMove) || isKingInCheck(transitBoard, whiteToMove)) {
            return false;
        }

        Board castleBoard = board.copy();
        castleBoard.execute(move);
        return !isKingInCheck(castleBoard, whiteToMove);
    }

    private static boolean isPromotionPiece(char piece) {
        return piece == 'q' || piece == 'r' || piece == 'b' || piece == 'n';
    }

    private static boolean isPathClear(Board board, Move move) {
        int rowStep = Integer.compare(move.getToRow(), move.getFromRow());
        int columnStep = Integer.compare(move.getToColumn(), move.getFromColumn());
        int row = move.getFromRow() + rowStep;
        int column = move.getFromColumn() + columnStep;

        while (row != move.getToRow() || column != move.getToColumn()) {
            if (board.getPiece(row, column) != ' ') {
                return false;
            }
            row += rowStep;
            column += columnStep;
        }
        return true;
    }

    private static boolean isInsideBoard(int row, int column) {
        return row >= 0 && row < 8 && column >= 0 && column < 8;
    }
}

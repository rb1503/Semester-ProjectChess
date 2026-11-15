public class Move {
    private final int fromRow;
    private final int fromColumn;
    private final int toRow;
    private final int toColumn;
    private final char promotionPiece;

    public Move(int fromRow, int fromColumn, int toRow, int toColumn) {
        this(fromRow, fromColumn, toRow, toColumn, ' ');
    }

    public Move(int fromRow, int fromColumn, int toRow, int toColumn, char promotionPiece) {
        this.fromRow = fromRow;
        this.fromColumn = fromColumn;
        this.toRow = toRow;
        this.toColumn = toColumn;
        this.promotionPiece = promotionPiece;
    }

    public int getFromRow() {
        return fromRow;
    }

    public int getFromColumn() {
        return fromColumn;
    }

    public int getToRow() {
        return toRow;
    }

    public int getToColumn() {
        return toColumn;
    }

    public char getPromotionPiece() {
        return promotionPiece;
    }

    public static Move parse(String text) {
        String[] squares = text.split("\\s+");
        if ((squares.length != 2 && squares.length != 3)
                || !isValidSquare(squares[0]) || !isValidSquare(squares[1])) {
            return null;
        }

        int fromColumn = Character.toLowerCase(squares[0].charAt(0)) - 'a';
        int fromRow = 8 - (squares[0].charAt(1) - '0');
        int toColumn = Character.toLowerCase(squares[1].charAt(0)) - 'a';
        int toRow = 8 - (squares[1].charAt(1) - '0');
        char promotionPiece = ' ';
        if (squares.length == 3) {
            if (squares[2].length() != 1) {
                return null;
            }
            promotionPiece = Character.toLowerCase(squares[2].charAt(0));
            if (promotionPiece != 'q' && promotionPiece != 'r'
                    && promotionPiece != 'b' && promotionPiece != 'n') {
                return null;
            }
        }

        return new Move(fromRow, fromColumn, toRow, toColumn, promotionPiece);
    }

    private static boolean isValidSquare(String square) {
        if (square.length() != 2) {
            return false;
        }

        char file = Character.toLowerCase(square.charAt(0));
        char rank = square.charAt(1);
        return file >= 'a' && file <= 'h' && rank >= '1' && rank <= '8';
    }
}

import java.util.Random;
import java.util.Scanner;

public class ChessGame {
    private final Scanner input;
    private final Board board;
    private final Random random;
    private boolean whiteToMove;
    private boolean playAgainstComputer;
    private String captureHistory;

    public ChessGame() {
        input = new Scanner(System.in);
        board = new Board();
        random = new Random();
        whiteToMove = true;
        playAgainstComputer = false;
        captureHistory = "";
    }

    public void start() {
        if (!chooseGameMode()) {
            return;
        }

        boolean gameRunning = true;

        while (gameRunning) {
            printBoardState();
            if (playAgainstComputer && !whiteToMove) {
                Move computerMove = chooseComputerMove();
                if (computerMove == null) {
                    System.out.println("Die KI konnte keinen gueltigen Zug finden.");
                    break;
                }
                System.out.println("Die KI zieht: " + formatMove(computerMove));
                gameRunning = finishMove(computerMove);
                continue;
            }

            System.out.println("Am Zug: " + getCurrentPlayerName());
            System.out.print("Zug eingeben > ");

            if (!input.hasNextLine()) {
                System.out.println("\nEingabe beendet. Die Partie wurde gestoppt.");
                break;
            }

            String line = input.nextLine().trim();
            if (line.equalsIgnoreCase("quit")) {
                System.out.println("Die Partie wurde beendet.");
                gameRunning = false;
                continue;
            }
            if (line.equalsIgnoreCase("resign")) {
                System.out.println(getCurrentPlayerName() + " gibt auf. "
                        + getOtherPlayerName() + " gewinnt.");
                gameRunning = false;
                continue;
            }
            if (line.equalsIgnoreCase("draw")) {
                if (playAgainstComputer) {
                    System.out.println("Die KI lehnt das Remisangebot ab.");
                    continue;
                }
                System.out.print(getOtherPlayerName() + ", Remis annehmen? (ja/nein) > ");
                if (!input.hasNextLine()) {
                    System.out.println("\nEingabe beendet. Die Partie wurde gestoppt.");
                    gameRunning = false;
                    continue;
                }
                String answer = input.nextLine().trim();
                if (answer.equalsIgnoreCase("ja") || answer.equalsIgnoreCase("yes")) {
                    System.out.println("Remis vereinbart.");
                    gameRunning = false;
                } else if (answer.equalsIgnoreCase("nein") || answer.equalsIgnoreCase("no")) {
                    System.out.println("Remis abgelehnt. " + getCurrentPlayerName()
                            + " bleibt am Zug.");
                } else {
                    System.out.println("Bitte mit ja oder nein antworten. "
                            + getCurrentPlayerName() + " bleibt am Zug.");
                }
                continue;
            }

            Move move = Move.parse(line);
            if (move == null && Move.isValidSquare(line)) {
                System.out.print("Zielfeld fuer " + line + " > ");
                if (!input.hasNextLine()) {
                    System.out.println("\nEingabe beendet. Die Partie wurde gestoppt.");
                    gameRunning = false;
                    continue;
                }
                move = Move.parse(line + " " + input.nextLine().trim());
            }
            if (move == null) {
                System.out.println("Ungueltige Eingabe. Beispiel: e2 e4 oder e7 e8 q.");
                continue;
            }

            String error = MoveValidator.validate(board, move, whiteToMove);
            if (error != null) {
                System.out.println("Ungueltiger Zug: " + error);
                continue;
            }

            gameRunning = finishMove(move);
        }
    }

    private boolean chooseGameMode() {
        System.out.println("Spielmodus waehlen:");
        System.out.println("1. Zwei Personen");
        System.out.println("2. Gegen die KI (du spielst Weiss)");

        while (input.hasNextLine()) {
            System.out.print("Auswahl (1 oder 2) > ");
            String choice = input.nextLine().trim();
            if (choice.equals("1")) {
                playAgainstComputer = false;
                return true;
            }
            if (choice.equals("2")) {
                playAgainstComputer = true;
                return true;
            }
            System.out.println("Bitte 1 oder 2 eingeben.");
        }

        System.out.println("Keine Auswahl eingegeben. Die Partie wurde nicht gestartet.");
        return false;
    }

    private boolean finishMove(Move move) {
        recordCapture(move);
        board.execute(move);
        whiteToMove = !whiteToMove;

        boolean kingInCheck = MoveValidator.isKingInCheck(board, whiteToMove);
        boolean hasLegalMove = MoveValidator.hasAnyLegalMove(board, whiteToMove);
        if (!hasLegalMove) {
            printBoardState();
            if (kingInCheck) {
                System.out.println("Schachmatt! " + getOtherPlayerName() + " gewinnt.");
            } else {
                System.out.println("Patt! Die Partie endet remis.");
            }
            return false;
        }
        if (kingInCheck) {
            System.out.println("Schach!");
        }
        return true;
    }

    private Move chooseComputerMove() {
        Move bestMove = null;
        int bestScore = -1;
        int equallyGoodMoves = 0;

        for (int fromRow = 0; fromRow < 8; fromRow++) {
            for (int fromColumn = 0; fromColumn < 8; fromColumn++) {
                char piece = board.getPiece(fromRow, fromColumn);
                if (piece == ' ' || Character.isUpperCase(piece)) {
                    continue;
                }

                for (int toRow = 0; toRow < 8; toRow++) {
                    for (int toColumn = 0; toColumn < 8; toColumn++) {
                        Move move = new Move(fromRow, fromColumn, toRow, toColumn);
                        if (Character.toLowerCase(piece) == 'p' && toRow == 7) {
                            move = new Move(fromRow, fromColumn, toRow, toColumn, 'q');
                        }

                        if (MoveValidator.validate(board, move, false) != null) {
                            continue;
                        }

                        int score = scoreComputerMove(move);
                        if (score > bestScore) {
                            bestMove = move;
                            bestScore = score;
                            equallyGoodMoves = 1;
                        } else if (score == bestScore) {
                            equallyGoodMoves++;
                            if (random.nextInt(equallyGoodMoves) == 0) {
                                bestMove = move;
                            }
                        }
                    }
                }
            }
        }
        return bestMove;
    }

    private int scoreComputerMove(Move move) {
        char capturedPiece = board.getPiece(move.getToRow(), move.getToColumn());
        char movingPiece = board.getPiece(move.getFromRow(), move.getFromColumn());
        if (capturedPiece == ' '
                && Character.toLowerCase(movingPiece) == 'p'
                && move.getFromColumn() != move.getToColumn()
                && move.getToRow() == board.getEnPassantRow()
                && move.getToColumn() == board.getEnPassantColumn()) {
            capturedPiece = board.getPiece(move.getFromRow(), move.getToColumn());
        }

        int score = getPieceValue(capturedPiece);
        if (move.getPromotionPiece() != ' ') {
            score += getPieceValue(move.getPromotionPiece()) - getPieceValue('p');
        }

        Board simulatedBoard = board.copy();
        simulatedBoard.execute(move);
        if (MoveValidator.isKingInCheck(simulatedBoard, true)) {
            score += 100;
        }
        return score;
    }

    private int getPieceValue(char piece) {
        char pieceType = Character.toLowerCase(piece);
        if (pieceType == 'p') return 1;
        if (pieceType == 'n' || pieceType == 'b') return 3;
        if (pieceType == 'r') return 5;
        if (pieceType == 'q') return 9;
        return 0;
    }

    private String formatMove(Move move) {
        String text = getSquareName(move.getFromRow(), move.getFromColumn())
                + " " + getSquareName(move.getToRow(), move.getToColumn());
        if (move.getPromotionPiece() != ' ') {
            text += " " + move.getPromotionPiece();
        }
        return text;
    }

    private void printBoardState() {
        board.print();
        System.out.println("Schlagverlauf:");
        if (captureHistory.isEmpty()) {
            System.out.println("  Noch keine Figuren geschlagen.");
        } else {
            System.out.println(captureHistory);
        }
        System.out.println();
    }

    private void recordCapture(Move move) {
        char movingPiece = board.getPiece(move.getFromRow(), move.getFromColumn());
        int capturedRow = move.getToRow();
        int capturedColumn = move.getToColumn();
        char capturedPiece = board.getPiece(capturedRow, capturedColumn);

        if (capturedPiece == ' '
                && Character.toLowerCase(movingPiece) == 'p'
                && move.getFromColumn() != move.getToColumn()
                && move.getToRow() == board.getEnPassantRow()
                && move.getToColumn() == board.getEnPassantColumn()) {
            capturedRow = move.getFromRow();
            capturedPiece = board.getPiece(capturedRow, capturedColumn);
        }

        if (capturedPiece == ' ') {
            return;
        }

        if (!captureHistory.isEmpty()) {
            captureHistory += "\n";
        }
        captureHistory += getPieceColorName(movingPiece) + " hat "
                + getPieceColorName(capturedPiece) + " den "
                + getPieceName(capturedPiece) + " auf "
                + getSquareName(capturedRow, capturedColumn) + " geschlagen.";
    }

    private String getPieceColorName(char piece) {
        if (Character.isUpperCase(piece)) {
            return "Weiss";
        }
        return "Schwarz";
    }

    private String getPieceName(char piece) {
        char pieceType = Character.toLowerCase(piece);
        if (pieceType == 'p') return "Bauern";
        if (pieceType == 'r') return "Turm";
        if (pieceType == 'n') return "Springer";
        if (pieceType == 'b') return "Laeufer";
        if (pieceType == 'q') return "Dame";
        return "Koenig";
    }

    private String getSquareName(int row, int column) {
        char file = (char) ('a' + column);
        int rank = 8 - row;
        return String.valueOf(file) + rank;
    }

    private String getCurrentPlayerName() {
        if (whiteToMove) {
            return "Weiss";
        }
        if (playAgainstComputer) {
            return "KI (Schwarz)";
        }
        return "Schwarz";
    }

    private String getOtherPlayerName() {
        if (whiteToMove) {
            if (playAgainstComputer) {
                return "KI (Schwarz)";
            }
            return "Schwarz";
        }
        return "Weiss";
    }
}

import java.util.Scanner;

public class ChessGame {
    private final Scanner input;
    private final Board board;
    private boolean whiteToMove;

    public ChessGame() {
        input = new Scanner(System.in);
        board = new Board();
        whiteToMove = true;
    }

    public void start() {
        boolean gameRunning = true;

        while (gameRunning) {
            board.print();
            System.out.println("To move: " + getCurrentPlayerName());
            System.out.print("Enter a move (e.g. e2 e4 or e7 e8 q), "
                    + "'draw', 'resign', or 'quit': ");

            if (!input.hasNextLine()) {
                System.out.println("\nInput ended. The game has been stopped.");
                break;
            }

            String line = input.nextLine().trim();
            if (line.equalsIgnoreCase("quit")) {
                System.out.println("The game has ended.");
                gameRunning = false;
                continue;
            }
            if (line.equalsIgnoreCase("resign")) {
                System.out.println(getCurrentPlayerName() + " resigns. " + getOtherPlayerName() + " wins.");
                gameRunning = false;
                continue;
            }
            if (line.equalsIgnoreCase("draw")) {
                System.out.print(getOtherPlayerName() + ", accept the draw? (yes/no): ");
                if (!input.hasNextLine()) {
                    System.out.println("\nInput ended. The game has been stopped.");
                    gameRunning = false;
                    continue;
                }
                String answer = input.nextLine().trim();
                if (answer.equalsIgnoreCase("yes")) {
                    System.out.println("Draw agreed.");
                    gameRunning = false;
                } else if (answer.equalsIgnoreCase("no")) {
                    System.out.println("Draw declined. " + getCurrentPlayerName() + " remains to move.");
                } else {
                    System.out.println("Please answer 'yes' or 'no'. " + getCurrentPlayerName()
                            + " remains to move.");
                }
                continue;
            }

            Move move = Move.parse(line);
            if (move == null) {
                System.out.println("Invalid input. Enter two squares, such as 'e2 e4', or a "
                        + "promotion move such as 'e7 e8 q'.");
                continue;
            }

            String error = MoveValidator.validate(board, move, whiteToMove);
            if (error != null) {
                System.out.println(error);
                continue;
            }

            board.execute(move);
            whiteToMove = !whiteToMove;

            boolean kingInCheck = MoveValidator.isKingInCheck(board, whiteToMove);
            boolean hasLegalMove = MoveValidator.hasAnyLegalMove(board, whiteToMove);
            if (!hasLegalMove) {
                board.print();
                if (kingInCheck) {
                    System.out.println("Checkmate! " + getOtherPlayerName() + " wins.");
                } else {
                    System.out.println("Stalemate! The game is a draw.");
                }
                gameRunning = false;
            } else if (kingInCheck) {
                System.out.println("Check!");
            }
        }
    }

    private String getCurrentPlayerName() {
        if (whiteToMove) {
            return "White";
        }
        return "Black";
    }

    private String getOtherPlayerName() {
        if (whiteToMove) {
            return "Black";
        }
        return "White";
    }
}

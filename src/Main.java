public class Main {
    public static void main(String[] args) {
        System.out.println("Two-player chess");
        System.out.println("Enter moves like 'e2 e4'; promote with a piece, e.g. 'e7 e8 q'.");
        System.out.println("Enter 'draw' to offer a draw, 'resign' to forfeit, or 'quit' to stop.");
        ChessGame game = new ChessGame();
        game.start();
    }
}

public class Main {
    public static void main(String[] args) {
        System.out.println("+-------------------------------------------+");
        System.out.println("|               SCHACH                      |");
        System.out.println("|          Konsolenspiel fuer zwei          |");
        System.out.println("+-------------------------------------------+");
        System.out.println("Zug eingeben: e2 e4");
        System.out.println("Oder zuerst das Startfeld eingeben: a2");
        System.out.println("Umwandlung: e7 e8 q (q, r, b oder n)");
        System.out.println("Befehle: draw = Remis anbieten, resign = aufgeben, quit = beenden");
        System.out.println();
        ChessGame game = new ChessGame();
        game.start();
    }
}

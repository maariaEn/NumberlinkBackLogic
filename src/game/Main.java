package game;

import game.controller.GameController;
import game.model.Board;
import game.model.TileColor;
import game.view.CLIView;
import game.view.GameView;

public class Main {
    public static void main(String[] args) {
        // 1. Inicjalizacja Modelu (plansza 5x5)
        Board board = new Board(5, 5);

        // Ustawienie początkowych punktów układanki (Endpoints)
        board.setTile(0, 0, TileColor.RED, true);
        board.setTile(0, 4, TileColor.RED, true);
        board.setTile(4, 4, TileColor.BLUE, true);
        board.setTile(4, 0, TileColor.BLUE, true);

        // 2. Inicjalizacja Widoku (pasywny interfejs konsolowy)
        GameView view = new CLIView();

        // 3. Inicjalizacja Kontrolera (łączy Model z Widokiem i automatycznie wstrzykuje listenera)
        GameController controller = new GameController(board, view);

        // Wyczyszczenie konsoli i narysowanie stanu startowego przed wejściem w pętlę
        view.clearScreen();
        view.displayBoard(board);

        // 4. Uruchomienie pętli nasłuchującej w widoku
        view.start();
    }
}
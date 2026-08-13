package game.controller;

import game.model.*;
import game.view.GameView;

public class GameController implements GameActionListener {
    private Board board;
    private final GameView view;
    private MoveHistory history;
    private final Generator generator;

    /**
     * Tworzy nowy kontroler gry, który zarządza logiką rozgrywki i interakcją między modelem a widokiem.
     * @param board
     * @param view
     */
    public GameController(Board board, GameView view) {
        this.board = board;
        this.view = view;
        this.history = new MoveHistory();
        this.generator = new Generator();

        this.view.setActionListener(this);
    }

    /**
     * Obsługuje żądanie ruchu od użytkownika. Sprawdza, czy ruch jest zgodny z zasadami gry, a następnie aktualizuje stan planszy i historię ruchów. Jeśli ruch jest nieprawidłowy, wyświetla odpowiedni komunikat.
     * @param x1
     * @param y1
     * @param x2
     * @param y2
     */
    @Override
    public void onMoveRequested(int x1, int y1, int x2, int y2) {
        if (!isMoveValid(x1, y1, x2, y2)) {
            view.showMessage("Błąd: Niedozwolony ruch.");
            return;
        }

        Tile fromTile = board.getTile(x1, y1);
        Tile toTile = board.getTile(x2, y2);

        TileColor activeColor = fromTile.getColor();
        TileColor targetPreviousColor = toTile.getColor();

        history.addMove(new Move(x2, y2, targetPreviousColor, activeColor));

        toTile.setColor(activeColor);

        view.displayBoard(board);

        if (board.isSolved()) {
            view.showMessage("GRATULACJE! Wszystkie pary zostały połączone. Łamigłówka rozwiązana!");
        }
    }

    /**
     * Obsługuje żądanie cofnięcia ruchu od użytkownika. Pobiera ostatni ruch z historii, przywraca stan planszy do stanu sprzed tego ruchu i aktualizuje widok. Jeśli nie ma ruchów do cofnięcia, wyświetla odpowiedni komunikat.
     */
    @Override
    public void onUndoRequested() {
        Move lastMove = history.undoMove();
        if (lastMove != null) {
            Tile tile = board.getTile(lastMove.getRow(), lastMove.getCol());
            tile.setColor(lastMove.getPreviousColor());
            view.showMessage("Cofnięto ruch.");
        } else {
            view.showMessage("Błąd: Brak historii ruchów do cofnięcia.");
        }
        view.displayBoard(board);
    }

    /**
     * Obsługuje żądanie zresetowania planszy od użytkownika. Czyści planszę, resetuje historię ruchów i aktualizuje widok. Wyświetla komunikat informujący o zresetowaniu planszy.
     */
    @Override
    public void onResetRequested() {
        board.clearBoard();
        while (!(history.undoMove() == null)) {
            history.undoMove();
        }
        view.showMessage("Zresetowano planszę.");
        view.displayBoard(board);
    }

    /**
     * Obsługuje żądanie wyjścia z gry od użytkownika. Wyświetla komunikat informujący o zamykaniu gry, a następnie kończy działanie programu.
     */
    @Override
    public void onExitRequested() {
        view.showMessage("Zamykanie gry...");
        System.exit(0);
    }


    /**
     * Obsługuje żądanie wygenerowania nowej planszy od użytkownika. Na podstawie podanego poziomu trudności oblicza odpowiednie wymiary planszy i liczbę par kolorów, a następnie używa generatora do stworzenia nowej planszy. Jeśli generowanie się powiedzie, aktualizuje stan gry i widok; w przeciwnym razie wyświetla komunikat o błędzie.
     * @param difficulty
     */
    @Override
    public void onGenerateRequested(int difficulty) {
        //dopasować czy ma to sens
        int rows = 5 + difficulty;
        int cols = 5 + difficulty;
        int pairs = 3 + difficulty;

        Board newBoard = generator.generateAuto(rows, cols, pairs);

        if (newBoard != null) {
            this.board = newBoard;
            this.history = new MoveHistory();
            view.showMessage("Pomyślnie wygenerowano nową planszę (Poziom: " + difficulty + ").");
        } else {
            view.showMessage("Błąd silnika: Nie udało się wygenerować układu w zadanym limicie prób.");
        }

        view.displayBoard(this.board);
    }

    @Override
    public void onSaveRequested(String filePath) {
        try {
            FileManager.saveGameState(this.board, filePath);
            view.showMessage("Pomyślnie zapisano stan gry do pliku: " + filePath);
        } catch (Exception e) {
            view.showMessage("Błąd zapisu: " + e.getMessage());
        }
    }

    @Override
    public void onLoadRequested(String filePath) {
        try {
            Board loadedBoard = FileManager.loadGameState(filePath);
            this.board = loadedBoard;
            this.history = new MoveHistory(); // Reset historii ruchów po wczytaniu
            view.showMessage("Pomyślnie wczytano stan gry z pliku: " + filePath);
            view.displayBoard(this.board);
        } catch (Exception e) {
            view.showMessage("Błąd wczytywania pliku: " + e.getMessage());
        }
    }

    @Override
    public void onHintRequested() {
        view.showMessage("Poszukiwanie podpowiedzi...");

        Solver solver = new Solver(this.board);
        Move hintMove = solver.getHint();

        if (hintMove != null) {
            int r = hintMove.getRow();
            int c = hintMove.getCol();
            TileColor suggestedColor = hintMove.getNewColor();

            Tile targetTile = board.getTile(r, c);
            TileColor oldColor = targetTile.getColor();

            history.addMove(new Move(r, c, oldColor, suggestedColor));
            targetTile.setColor(suggestedColor);

            view.showMessage("Podpowiedź: Dodano kolor " + suggestedColor.name() + " na polu (" + r + ", " + c + ").");
            view.displayBoard(this.board);

            if (board.isSolved()) {
                view.showMessage("GRATULACJE! Wszystkie pary zostały połączone. Łamigłówka rozwiązana!");
            }

        } else {
            view.showMessage("Brak podpowiedzi, twoje ruchy blokują rozwiązanie, użyj 'cofnij' lub 'reset'.");
        }
    }
    @Override
    public void onPrintRequested(String filePath) {
        if (filePath != null && !filePath.toLowerCase().endsWith(".html")) {
            filePath += ".html";
        }
        try {
            FileManager.exportForPrint(this.board, filePath);
            view.showMessage("Pomyślnie wygenerowano plik z planszą (HTML): " + filePath);
        } catch (Exception e) {
            view.showMessage("Błąd eksportu: " + e.getMessage());
        }

        view.displayBoard(this.board);
    }


    /**
     * Sprawdza, czy ruch z (x1, y1) do (x2, y2) jest zgodny z zasadami gry. Ruch jest ważny jeśli:
     * 1. Oba pola istnieją na planszy.
     * 2. Odległość między polami wynosi dokładnie 1 (metryka Manhattan).
     * 3. Pole startowe ma aktywny kolor (nie jest puste).
     * 4. Jeśli pole docelowe jest punktem końcowym, jego kolor musi pasować do koloru prowadzonej ścieżki.
     * 5. Dodatkowe zasady (np. nie można nadpisać innej ścieżki) mogą być dodane w przyszłości.
     * @param x1 
     * @param y1
     * @param x2
     * @param y2
     * @return true, jeśli ruch jest ważny, false w przeciwnym razie.
     */
    private boolean isMoveValid(int x1, int y1, int x2, int y2) {
        if (x1 < 0 || x1 >= board.getRowCount() || y1 < 0 || y1 >= board.getColCount()) return false;
        if (x2 < 0 || x2 >= board.getRowCount() || y2 < 0 || y2 >= board.getColCount()) return false;

        Tile fromTile = board.getTile(x1, y1);
        Tile toTile = board.getTile(x2, y2);

        if (fromTile == null || toTile == null) return false;
        if (Math.abs(x1 - x2) + Math.abs(y1 - y2) != 1) return false;
        if (fromTile.getColor() == TileColor.EMPTY) return false;

        if (!board.isHead(x1, y1)) return false;

        if (toTile.isEndpoint() && toTile.getColor() != fromTile.getColor()) return false;

        return true;
    }
}
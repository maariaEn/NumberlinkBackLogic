package game.view;

import game.controller.GameActionListener;
import game.model.Board;
import game.model.Tile;
import java.util.Scanner;

/**
 * Klasa implementująca interfejs GameView, zapewniająca interfejs wiersza poleceń (CLI)
 * do wizualizacji stanu gry. Wykorzystuje kody ucieczki ANSI do generowania kolorowej
 * planszy w konsoli. Odpowiada za wyświetlanie menu, pobieranie i wstępne parsowanie
 * wejścia użytkownika oraz przekazywanie żądań do warstwy kontrolera.
 */
public class CLIView implements GameView {
    private final Scanner scanner;
    private GameActionListener listener;

    /**
     * Tworzy nową instancję widoku konsolowego, inicjalizując skaner strumienia wejściowego.
     */
    public CLIView() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Wyświetla aktualny stan planszy w konsoli.
     * Wykorzystuje buforowanie za pomocą StringBuilder w celu optymalizacji operacji wejścia/wyjścia.
     * Każdy kafelek jest formatowany odpowiednim kolorem ANSI zdefiniowanym w modelu.
     *
     * @param board Obiekt planszy reprezentujący aktualny stan rozgrywki.
     */
    @Override
    public void displayBoard(Board board) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n--- PLANSZA ---\n");

        for (int r = 0; r < board.getRowCount(); r++) {
            for (int c = 0; c < board.getColCount(); c++) {
                Tile tile = board.getTile(r, c);

                // Sprawdzenie na bieżąco, czy pole to czubek wężyka
                String marker = board.isHead(r, c) ? "*" : " ";

                sb.append(tile.getColor().getAnsiCode())
                        .append(tile.getColor().getSymbol())
                        .append(marker)
                        .append("\u001B[0m");
            }
            sb.append("\n");
        }
        sb.append("---------------");

        System.out.println(sb.toString());
    }

    /**
     * Wyświetla sformatowany komunikat systemowy dla użytkownika.
     *
     * @param message Treść komunikatu do wyświetlenia.
     */
    @Override
    public void showMessage(String message) {
        System.out.println(">>> " + message);
    }

    /**
     * Wyświetla ramkę z pełnym menu dostępnych komend w grze.
     */
    @Override
    public void showMenu() {
        System.out.println("\n+----+-------------------------------------------------+");
        System.out.println("|                      MENU                       |");
        System.out.println("+----+-------------------------------------------------+");
        System.out.println("| 1. | ruch <w1> <k1> <w2> <k2>                        |");
        System.out.println("| 2. | cofnij                                          |");
        System.out.println("| 3. | reset                                           |");
        System.out.println("| 4. | hint                                            |");
        System.out.println("| 5. | generuj <poziom_trudnosci>                      |");
        System.out.println("| 6. | zapisz <sciezka_do_pliku>                       |");
        System.out.println("| 7. | wczytaj <sciezka_do_pliku>                      |");
        System.out.println("| 8. | drukuj <sciezka_do_pliku>                       |");
        System.out.println("| 9. | wyjdz                                           |");
        System.out.println("+----+-------------------------------------------------+");
        System.out.print("Wpisz komendę: ");
    }

    /**
     * Pobiera wiersz tekstu od użytkownika i usuwa białe znaki z brzegów.
     *
     * @return Oczyszczony ciąg znaków wprowadzony przez gracza.
     */
    @Override
    public String getUserInput() {
        return scanner.nextLine().trim();
    }

    /**
     * Czyści ekran konsoli przy użyciu standardowych kodów sterujących ANSI.
     */
    @Override
    public void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    /**
     * Rejestruje słuchacza zdarzeń (kontroler), który będzie przetwarzał akcje gracza.
     *
     * @param listener Implementacja interfejsu GameActionListener.
     */
    @Override
    public void setActionListener(GameActionListener listener) {
        this.listener = listener;
    }

    /**
     * Uruchamia główną pętlę widoku, oczekując na komendy użytkownika.
     * Przed uruchomieniem weryfikuje, czy kontroler został poprawnie wstrzyknięty.
     */
    @Override
    public void start() {
        if (listener == null) {
            throw new IllegalStateException("Błąd krytyczny: Widok uruchomiony bez podpiętego kontrolera!");
        }

        while (true) {
            showMenu();
            String input = getUserInput();
            processInput(input);
        }
    }

    /**
     * Parsuje surowe wejście tekstowe, wykonuje podstawową walidację typów
     * i deleguje wykonanie logiki biznesowej do podpiętego kontrolera.
     *
     * @param input Komenda wpisana przez użytkownika.
     */
    private void processInput(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return;

        try {
            switch (parts[0].toLowerCase()) {
                case "ruch":
                case "1":
                    if (parts.length == 5) {
                        int r1 = Integer.parseInt(parts[1]);
                        int c1 = Integer.parseInt(parts[2]);
                        int r2 = Integer.parseInt(parts[3]);
                        int c2 = Integer.parseInt(parts[4]);
                        listener.onMoveRequested(r1, c1, r2, c2);
                    } else {
                        showMessage("Błąd składni. Użyj: ruch <w1> <k1> <w2> <k2> lub 1 <w1> <k1> <w2> <k2>");
                    }
                    break;
                case "cofnij":
                case "2":
                    listener.onUndoRequested();
                    break;
                case "reset":
                case "3":
                    listener.onResetRequested();
                    break;
                case "hint":
                case "4":
                    listener.onHintRequested();
                    break;
                case "generuj":
                case "5":
                    if (parts.length == 2) {
                        int difficulty = Integer.parseInt(parts[1]);
                        listener.onGenerateRequested(difficulty);
                    } else {
                        showMessage("Błąd składni. Użyj: generuj <trudnosc> lub 5 <trudnosc>");
                    }
                    break;
                case "zapisz":
                case "6":
                    if (parts.length == 2) {
                        listener.onSaveRequested(parts[1]);
                    } else {
                        showMessage("Błąd składni. Użyj: zapisz <sciezka> lub 6 <sciezka>");
                    }
                    break;
                case "wczytaj":
                case "7":
                    if (parts.length == 2) {
                        listener.onLoadRequested(parts[1]);
                    } else {
                        showMessage("Błąd składni. Użyj: wczytaj <sciezka> lub 7 <sciezka>");
                    }
                    break;
                case "drukuj":
                case "8":
                    if (parts.length == 2) {
                        listener.onPrintRequested(parts[1]);
                    } else {
                        showMessage("Błąd składni. Użyj: drukuj <sciezka> lub 8 <sciezka>");
                    }
                    break;
                case "wyjdz":
                case "9":
                    listener.onExitRequested();
                    break;
                default:
                    showMessage("Nieznana komenda. Wybierz poprawną opcję z menu.");
            }
        } catch (NumberFormatException e) {
            showMessage("Błąd: Argumenty liczbowe (współrzędne, poziom trudności) muszą być liczbami całkowitymi!");
        } catch (UnsupportedOperationException e) {
            showMessage("INFO: " + e.getMessage());
        }
    }
}
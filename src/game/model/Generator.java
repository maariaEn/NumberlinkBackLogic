package game.model;

import java.util.Random;

/**
 * A generator is responsible for creating new, solvable game boards.
 */

public class Generator {
    private final Random random = new Random();

    /**
     * Automatically generates a valid and solvable Numberlink board with the specified dimensions
     * and number of endpoint pairs using a generate-and-verify approach.
     *
     * @param rows  the number of rows for the new board
     * @param cols  the number of columns for the new board
     * @param pairs the number of color pairs (endpoints) to place on the board
     * @return a freshly cleared Board instance containing only the valid endpoints, or null if generation fails
     */

    public Board generateAuto(int rows, int cols, int pairs) {
        TileColor[] colors = {TileColor.RED, TileColor.GREEN, TileColor.BLUE, TileColor.YELLOW, TileColor.MAGENTA};
        int maxAttempts = 50; // Max liczba prób

        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            Board board = new Board(rows, cols);
            int placedPairs = 0;
            int pathAttempts = 0;

            while (placedPairs < pairs && placedPairs < colors.length && pathAttempts < 100) {
                pathAttempts++;
                int r = random.nextInt(rows);
                int c = random.nextInt(cols);

                if (board.getTile(r, c).getColor() == TileColor.EMPTY) {
                    if (createRandomPath(board, r, c, colors[placedPairs])) {
                        placedPairs++;
                    }
                }
            }

            if (placedPairs == pairs) {

                //printDebugBoard(board, "Próba " + attempt + " - generowanie");
                board.clearBoard();
                printDebugBoard(board, "Próba " + attempt + " - wyczyszczone - idzie do solvera");

                Solver solver = new Solver(board);
                if (solver.solve()) {
                    board.clearBoard();

                    //printDebugBoard(board, "Solver potwierdził.");
                    return board;
                } else {
                    //System.out.println("-> Solver odrzucił.");
                }
            }
        }

        return null; // W razie sytuacji gdzie sie nie uda wygenerowac planszy - zwraca null
    }

    /**
     * Generates a randomized path for a specific color starting from a given coordinate using
     * a random-walk approach, establishing the endpoints of the path.
     *
     * @param board the board on which the path is carved
     * @param r     the starting row coordinate
     * @param c     the starting column coordinate
     * @param color the color to use for the path and its endpoints
     * @return true if a path of acceptable length was successfully carved, false otherwise
     */

    private boolean createRandomPath(Board board, int r, int c, TileColor color) {
        int length = random.nextInt(4) + 3;
        int currR = r, currC = c;

        // Stawia start
        board.setTile(currR, currC, color, true);

        for (int i = 0; i < length; i++) {
            int[][] dirs = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
            shuffleArray(dirs);

            boolean moved = false;
            for (int[] d : dirs) {
                int nr = currR + d[0], nc = currC + d[1];
                if (nr >= 0 && nr < board.getRowCount() && nc >= 0 && nc < board.getColCount()
                        && board.getTile(nr, nc).getColor() == TileColor.EMPTY) {

                    currR = nr; currC = nc;
                    board.getTile(currR, currC).setColor(color);
                    moved = true;
                    break;
                }
            }
            if (!moved) break;
        }

        // Stawia koniec (musi być co najmniej 1 krok od startu)
        if (currR == r && currC == c) {
            board.setTile(r, c, TileColor.EMPTY, false); // Cofnij jeśli się nie udało
            return false;
        }

        board.setTile(currR, currC, color, true);
        return true;
    }

    /**
     * Randomly shuffles a 2D array of directional vectors to ensure unbiased exploration
     * of directions during random-walk generation.
     *
     * @param array the 2D array of directions to be shuffled in place
     */

    private void shuffleArray(int[][] array) {
        for (int i = array.length - 1; i > 0; i--) {
            int index = random.nextInt(i + 1);
            int[] a = array[index];
            array[index] = array[i];
            array[i] = a;
        }
    }

    /**
     * A developer utility method that prints a colored visual representation of the board state
     * into the terminal console for debugging purposes.
     *
     * @param board   the board to display
     * @param message a description message to print above the debug visualization
     */

    private static final boolean DEBUG = false;

    private void printDebugBoard(Board board, String message) {
        if (!DEBUG) return;
        {
            System.out.println("\n- Debug: " + message + " -");
            for (int r = 0; r < board.getRowCount(); r++) {
                for (int c = 0; c < board.getColCount(); c++) {
                    Tile t = board.getTile(r, c);
                    if (t.getColor() == TileColor.EMPTY) {
                        System.out.print(". ");
                    } else {

                        System.out.print(t.getColor().getAnsiCode() + t.getColor().getSymbol() + "\u001B[0m ");
                    }
                }
                System.out.println();
            }
            System.out.println("----------------------------");
        }
    }
}

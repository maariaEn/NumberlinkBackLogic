package game.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A solver is responsible for finding a valid solution for the game board and providing hints.
 */

public class Solver {
    private final Board board;

    /**
     * Constructs a Solver instance with a reference to the game board.
     *
     * @param board the game board to be solved
     */

    public Solver(Board board) {
        this.board = board;
    }

    /**
     * Solves the Numberlink puzzle on the current board using a backtracking algorithm.
     * Clears the board of any existing player paths before attempting to find a solution.
     *
     * @return true if a valid solution is found, false otherwise
     */
    public boolean solve() {
        board.clearBoard();
        List<TileColor> colors = getColorsOnBoard();
        if (colors.isEmpty()) return false;

        if (backtrack(0, colors)) {
            // Sprawdzenie czy cała plansza jest wypełniona - prawdopodobnie nie będzie użyte
            //for (int r = 0; r < board.getRowCount(); r++) {
            //    for (int c = 0; c < board.getColCount(); c++) {
            //        if (board.getTile(r, c).getColor() == TileColor.EMPTY) {
            //            return false;
            //        }
            //    }
            //}
            return true;
        }
        return false;
    }

    /**
     * Calculates a single valid move as a hint for the player.
     * It simulates solving a copy of the board in the background to ensure accuracy
     * without disturbing the player's current progress.
     *
     * @return a Move object representing the suggested hint, or null if no solution is possible
     */

    public Move getHint() {
        for (int r = 0; r < board.getRowCount(); r++) {
            for (int c = 0; c < board.getColCount(); c++) {

                if (board.getTile(r, c).getColor() != TileColor.EMPTY && board.isHead(r, c)) {
                    TileColor headColor = board.getTile(r, c).getColor();

                    int[][] dirs = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
                    for (int[] d : dirs) {
                        int nr = r + d[0];
                        int nc = c + d[1];

                        if (nr >= 0 && nr < board.getRowCount() && nc >= 0 && nc < board.getColCount()) {
                            Tile nextTile = board.getTile(nr, nc);

                            boolean isEmpty = nextTile.getColor() == TileColor.EMPTY;
                            boolean isTarget = nextTile.isEndpoint()
                                    && nextTile.getColor() == headColor
                                    && board.isHead(nr, nc);

                            if (isEmpty || isTarget) {
                                Board tempBoard = copyBoard(this.board);
                                Tile tempNext = tempBoard.getTile(nr, nc);
                                TileColor prevColor = tempNext.getColor();

                                tempNext.setColor(headColor);

                                Solver tempSolver = new Solver(tempBoard);

                                if (tempSolver.solveFromCurrentState()) {
                                    return new Move(nr, nc, prevColor, headColor);
                                }
                            }
                        }
                    }
                }
            }
        }

        // Zwróci null jeśli gracz zapędził się w kozi róg
        return null;
    }

    private boolean solveFromCurrentState() {
        List<TileColor> colors = getColorsOnBoard();
        return backtrackFromCurrentState(0, colors);
    }

    private boolean backtrackFromCurrentState(int colorIndex, List<TileColor> colors) {
        if (colorIndex >= colors.size())
            return board.isSolved();

        TileColor color = colors.get(colorIndex);

        List<int[]> heads = new ArrayList<>();
        for (int r = 0; r < board.getRowCount(); r++) {
            for (int c = 0; c < board.getColCount(); c++) {
                if (board.getTile(r, c).getColor() == color && board.isHead(r, c)) {
                    heads.add(new int[]{r, c});
                }
            }
        }

        if (heads.isEmpty()) return backtrackFromCurrentState(colorIndex + 1, colors);

        if (heads.size() == 2) {
            return findPathForCurrentState(heads.get(0)[0], heads.get(0)[1], heads.get(1)[0], heads.get(1)[1], color, colorIndex, colors);
        }
        return false;
    }

    private boolean findPathForCurrentState(int r, int c, int targetR, int targetC, TileColor color, int colorIndex, List<TileColor> colors) {
        if (r == targetR && c == targetC) return backtrackFromCurrentState(colorIndex + 1, colors);

        int[][] dirs = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
        for (int[] d : dirs) {
            int nr = r + d[0], nc = c + d[1];

            if (nr >= 0 && nr < board.getRowCount() && nc >= 0 && nc < board.getColCount()) {
                Tile next = board.getTile(nr, nc);
                boolean isTarget = (nr == targetR && nc == targetC);

                if (next.getColor() == TileColor.EMPTY || isTarget) {

                    // USUNIĘTO WADLIWY BLOK SPRAWDZAJĄCY blockedNeighbors

                    TileColor old = next.getColor();
                    if (!isTarget) next.setColor(color);

                    if (findPathForCurrentState(nr, nc, targetR, targetC, color, colorIndex, colors)) return true;

                    if (!isTarget) next.setColor(old);
                }
            }
        }
        return false;
    }

    /**
     * A helper method that manages the sequence of color connections.
     * It coordinates moving from solving one color path to the next in the list.
     *
     * @param colorIndex the index of the current color being processed
     * @param colors     the list of all distinct endpoint colors present on the board
     * @return true if all colors are successfully connected, false if backtracking is required
     */

    private boolean backtrack(int colorIndex, List<TileColor> colors) {
        if (colorIndex >= colors.size())
            return board.isSolved();

        TileColor color = colors.get(colorIndex);
        int[] start = findEndpoint(color, null);
        int[] end = findEndpoint(color, start);

        return findPath(start[0], start[1], end[0], end[1], color, colorIndex, colors);
    }

    /**
     * Recursively explores paths in four directions (up, down, left, right) to connect
     * a start endpoint to a target endpoint for a specific color.
     *
     * @param r          the current row index
     * @param c          the current column index
     * @param targetR    the target endpoint's row index
     * @param targetC    the target endpoint's column index
     * @param color      the color of the path being created
     * @param colorIndex the current color index in the global list of colors
     * @param colors     the list of all distinct endpoint colors on the board
     * @return true if a complete path to the target is found and subsequent colors can be solved, false otherwise
     */

    private boolean findPath(int r, int c, int targetR, int targetC, TileColor color, int colorIndex, List<TileColor> colors) {
        if (r == targetR && c == targetC) {
            return backtrack(colorIndex + 1, colors);
        }

        // Kierunki
        int[][] dirs = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

        for (int[] d : dirs) {
            int nr = r + d[0], nc = c + d[1];

            if (isValidForSolver(nr, nc, color, targetR, targetC)) {
                Tile nextTile = board.getTile(nr, nc);
                TileColor oldColor = nextTile.getColor();

                // Wykonanie ruchu (o ile to nie koniec)
                if (!nextTile.isEndpoint()) nextTile.setColor(color);

                if (findPath(nr, nc, targetR, targetC, color, colorIndex, colors)) return true;

                // Cofniecie zmiany
                if (!nextTile.isEndpoint()) nextTile.setColor(oldColor);
            }
        }
        return false;
    }

    /**
     * Validates whether a specific cell coordinate is a permissible step for the solver.
     * A step is valid if it is within bounds and the cell is empty or is the target endpoint.
     *
     * @param r     the row index to validate
     * @param c     the column index to validate
     * @param color the color of the current path
     * @param tr    the target endpoint's row index
     * @param tc    the target endpoint's column index
     * @return true if the coordinate is valid for a move, false otherwise
     */

    private boolean isValidForSolver(int r, int c, TileColor color, int tr, int tc) {
        if (r < 0 || r >= board.getRowCount() || c < 0 || c >= board.getColCount()) return false;
        Tile t = board.getTile(r, c);
        // Można wejść na pole puste / na punkt końcowy tego samego koloru
        if (t.isEndpoint()) return r == tr && c == tc;
        return t.getColor() == TileColor.EMPTY;
    }

    /**
     * Scans the entire board to identify and collect all unique endpoint colors.
     *
     * @return a list containing all unique TileColor enums that act as endpoints on the board
     */

    private List<TileColor> getColorsOnBoard() {
        List<TileColor> colors = new ArrayList<>();
        for (int r = 0; r < board.getRowCount(); r++) {
            for (int c = 0; c < board.getColCount(); c++) {
                Tile t = board.getTile(r, c);
                if (t.isEndpoint() && !colors.contains(t.getColor())) {
                    colors.add(t.getColor());
                }
            }
        }
        return colors;
    }

    /**
     * Finds the coordinates of an endpoint matching the given color. Allows excluding one specific
     * coordinate pair to easily locate the second endpoint of the same color.
     *
     * @param color   the color of the endpoint to find
     * @param exclude a coordinate array [row, col] to ignore, or null if no coordinates should be excluded
     * @return an integer array containing [row, col] of the found endpoint
     * @throws RuntimeException if the endpoint for the specified color cannot be found
     */

    private int[] findEndpoint(TileColor color, int[] exclude) {
        for (int r = 0; r < board.getRowCount(); r++) {
            for (int c = 0; c < board.getColCount(); c++) {
                Tile t = board.getTile(r, c);
                if (t.isEndpoint() && t.getColor() == color) {
                    if (exclude == null || (exclude[0] != r || exclude[1] != c)) return new int[]{r, c};
                }
            }
        }
        throw new RuntimeException("Nie znaleziono punktu dla koloru: " + color);
    }

    /**
     * Creates a deep copy of the given board structure, preserving tile states and endpoints.
     * This prevents simulation steps from mutating the active game state.
     *
     * @param original the original board to be cloned
     * @return a new Board instance with identical dimensions and tile configuration
     */

    private Board copyBoard(Board original) {
        Board copy = new Board(original.getRowCount(), original.getColCount());
        for (int r = 0; r < original.getRowCount(); r++) {
            for (int c = 0; c < original.getColCount(); c++) {
                Tile o = original.getTile(r, c);
                copy.setTile(r, c, o.getColor(), o.isEndpoint());
            }
        }
        return copy;
    }
}
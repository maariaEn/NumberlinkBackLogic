package game.model;

/**
 * A move is a single action taken by a player.
 */
public class Move {
    private final int row;
    private final int col;
    private final TileColor previousColor;
    private final TileColor newColor;

    /**
     * Creates a new move.
     * @param row The row of the tile that was changed.
     * @param col The column of the tile that was changed.
     * @param previousColor The color of the tile before the move.
     * @param newColor The color of the tile after the move.
     */
    public Move(int row, int col, TileColor previousColor, TileColor newColor) {
        this.row = row;
        this.col = col;
        this.previousColor = previousColor;
        this.newColor = newColor;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public TileColor getPreviousColor() { return previousColor; }
    public TileColor getNewColor() { return newColor; }
}

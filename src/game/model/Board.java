package game.model;

/**
 * The game board for Numberlink. It consists of a grid of tiles.
 * It manages a 2D array of tiles and their state
 */
public class Board {
    private final int rowCount;
    private final int colCount;
    private final Tile[][] tiles;

    /**
     * Constructor for the board. Initializes the tiles based on the given row and column count.
     * @param rowCount The number of rows in the board.
     * @param colCount The number of columns in the board.
     */
    public Board(int rowCount, int colCount) {
        this.rowCount = rowCount;
        this.colCount = colCount;
        this.tiles = new Tile[rowCount][colCount];

        initalizeEmptyBoard();
    }

    /**
     * Initializes the board with empty tiles. Each tile is set to the default state (color: EMPTY, isEndpoint: false).
     */
    private void initalizeEmptyBoard(){
        for(int r = 0; r < rowCount; r++){
            for(int c = 0; c < colCount; c++){
                tiles[r][c] = new Tile();
            }
        }
    }

    /**
     * Gets the tile at the specified row and column. If the coordinates are out of bounds, an IndexOutOfBoundsException is thrown.
     * @param row The row index of the tile.
     * @param col The column index of the tile.
     * @return The tile at the specified coordinates.
     */
    public Tile getTile(int row, int col){
        if(row >= 0 && row < rowCount && col >= 0 && col < colCount){
            return tiles[row][col];
        }
        throw new IndexOutOfBoundsException("Row or column index is out of bounds.");
    }

    /**
     * Sets the tile at the specified row and column with the given color and endpoint status. If the coordinates are out of bounds, an IndexOutOfBoundsException is thrown.
     * @param row The row index of the tile.
     * @param col The column index of the tile.
     * @param color The color to set for the tile. Uses Enum TileColor.
     * @param isEndpoint Whether the tile is an endpoint or not.
     */
    public void setTile(int row, int col, TileColor color, boolean isEndpoint){
        if(isValidCoordinate(row,col)){
            tiles[row][col] = new Tile(color, isEndpoint);
        } else {
            throw new IndexOutOfBoundsException("Row or column index is out of bounds.");
        }
    }

    /**
     * Clears the board by setting all non-endpoint tiles to the EMPTY color. Endpoint tiles remain unchanged.
     */
    public void clearBoard(){
        for(int row = 0; row < rowCount; row++){
            for(int col = 0; col < colCount; col++){
                if(!tiles[row][col].isEndpoint()){
                    tiles[row][col].setColor(TileColor.EMPTY);
                }
            }
        }
    }

    /**
     * Validates if the given row and column indices are within the bounds of the board.
     * @param row The row index to validate.
     * @param col The column index to validate.
     * @return true if the coordinates are valid, false otherwise.
     */
    private boolean isValidCoordinate(int row, int col){
        return row >= 0 && row < rowCount && col >= 0 && col < colCount;
    }

    /**
     * metoda dynamicznie weryfikująca czubek węża
     * @param r
     * @param c
     * @return
     */

    public boolean isHead(int r, int c) {
        Tile targetTile = getTile(r, c);
        TileColor color = targetTile.getColor();

        if (color == TileColor.EMPTY) return false;

        int[] end1 = null;
        int[] end2 = null;
        for (int i = 0; i < rowCount; i++) {
            for (int j = 0; j < colCount; j++) {
                Tile t = getTile(i, j);
                if (t.isEndpoint() && t.getColor() == color) {
                    if (end1 == null) end1 = new int[]{i, j};
                    else end2 = new int[]{i, j};
                }
            }
        }

        if (end1 == null || end2 == null) return false;

        boolean[][] visited1 = new boolean[rowCount][colCount];
        int[] tip1 = tracePath(end1[0], end1[1], visited1);

        if (tip1[0] == end2[0] && tip1[1] == end2[1]) {
            return false;
        }

        boolean[][] visited2 = new boolean[rowCount][colCount];
        int[] tip2 = tracePath(end2[0], end2[1], visited2);

        return (r == tip1[0] && c == tip1[1]) || (r == tip2[0] && c == tip2[1]);
    }

    private int[] tracePath(int startR, int startC, boolean[][] visited) {
        TileColor color = getTile(startR, startC).getColor();
        int currR = startR;
        int currC = startC;
        visited[currR][currC] = true;

        boolean moved;
        do {
            moved = false;
            int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] d : dirs) {
                int nr = currR + d[0];
                int nc = currC + d[1];

                if (nr >= 0 && nr < rowCount && nc >= 0 && nc < colCount && !visited[nr][nc]) {
                    if (getTile(nr, nc).getColor() == color) {
                        currR = nr;
                        currC = nc;
                        visited[currR][currC] = true;
                        moved = true;
                        break;
                    }
                }
            }
        } while (moved);

        return new int[]{currR, currC};
    }


    public int getRowCount(){return rowCount;}
    public int getColCount(){return colCount;}

    /**
     * Sprawdza, czy łamigłówka została poprawnie rozwiązana.
     * @return true jeśli wszystkie pary punktów zostały połączone.
     */

    public boolean isSolved() {
        java.util.List<TileColor> colors = new java.util.ArrayList<>();
        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < colCount; c++) {
                Tile t = getTile(r, c);
                if (t.isEndpoint() && !colors.contains(t.getColor())) {
                    colors.add(t.getColor());
                }
            }
        }

        if (colors.isEmpty()) return false;

        for (TileColor color : colors) {
            int[] end1 = null;
            int[] end2 = null;
            int totalColorTiles = 0;

            for (int i = 0; i < rowCount; i++) {
                for (int j = 0; j < colCount; j++) {
                    Tile t = getTile(i, j);
                    if (t.getColor() == color) {
                        totalColorTiles++;
                        if (t.isEndpoint()) {
                            if (end1 == null) end1 = new int[]{i, j};
                            else end2 = new int[]{i, j};
                        }
                    }
                }
            }

            if (end1 == null || end2 == null) return false;

            boolean[][] visited = new boolean[rowCount][colCount];
            int[] tip = tracePath(end1[0], end1[1], visited);

            if (tip[0] != end2[0] || tip[1] != end2[1]) {
                return false;
            }

            int visitedCount = 0;
            for (int i = 0; i < rowCount; i++) {
                for (int j = 0; j < colCount; j++) {
                    if (visited[i][j]) visitedCount++;
                }
            }

            if (visitedCount != totalColorTiles) {
                return false;
            }
        }
        return true;
    }
}

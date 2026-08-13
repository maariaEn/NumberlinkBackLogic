package game.model;

/**
 * The color of a tile. Shortcut to not use color hex codes.
 */
public enum TileColor {
    /**
    *first value is the hex code, second value is the ANSI escape code for console coloring, third value is a symbol for text representation
    */
     RED("#FF0000", "\u001B[31m", '1'),
    GREEN("#00FF00", "\u001B[32m", '2'),
    BLUE("#0000FF", "\u001B[34m", '3'),
    YELLOW("#FFFF00", "\u001B[33m", '4'),
    MAGENTA("#FF00FF", "\u001B[35m", '5'),
    EMPTY("#FFFFFF", "\u001B[0m", '0'); // Empty tile, no color

    private final String hexCode;
    private final String ansiCode;
    private final char symbol;

    TileColor(String hexCode, String ansiCode, char symbol) {
        this.hexCode = hexCode;
        this.ansiCode = ansiCode;
        this.symbol = symbol;
    }

    public String getHexCode() {return hexCode;}
    public String getAnsiCode() {return ansiCode;}
    public char getSymbol() {return symbol;}
}

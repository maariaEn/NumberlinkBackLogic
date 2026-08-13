package game.model;

/**
 * A tile is a single square on the game board. I
 */
public class Tile {
    private TileColor color;
    private boolean isEndpoint;

    /**
     * Default constructor for an empty tile. The color is set to EMPTY and isEndpoint is set to false.
     */
    public Tile(){
        this.color = TileColor.EMPTY;
        this.isEndpoint = false;
    }

    /**
     * Constructor for a tile with a specific color and endpoint status.
     * @param color The color of the tile. Uses Enum TileColor.
     * @param isEndpoint Whether the tile is an endpoint or not.
     */
    public Tile(TileColor color, boolean isEndpoint) {
        this.color = color;
        this.isEndpoint = isEndpoint;
    }

    /**
     * Sets the color of the tile. If the tile is an endpoint, the color cannot be changed.
     * @param color The new color of the tile. Uses Enum TileColor.
     */
    public void setColor(TileColor color) {
        if(!isEndpoint) {
            this.color = color;
        }
    }

    /**
     * Gets the color of the tile.
     * @return The color of the tile. Uses Enum TileColor.
     */
    public TileColor getColor() {
        return color;
    }

    /**
     * Checks if the tile is an endpoint.
     * @return
     */
    public boolean isEndpoint(){
        return isEndpoint;
    }
}

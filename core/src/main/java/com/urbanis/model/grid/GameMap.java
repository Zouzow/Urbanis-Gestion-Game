package com.urbanis.model.grid;

import java.util.Objects;

/**
 * Pure domain representation of the 2D grid of {@link Tile} objects.
 */
public final class GameMap {

    private final int width;
    private final int height;
    private final Tile[][] tiles;

    /**
     * Creates a new game map from a non-empty rectangular grid of tiles.
     *
     * @param tiles 2D grid indexed as {@code tiles[x][y]}
     * @throws NullPointerException     if {@code tiles} or any column/tile is {@code null}
     * @throws IllegalArgumentException if the grid is empty or not rectangular
     */
    public GameMap(Tile[][] tiles) {
        Objects.requireNonNull(tiles, "tiles grid must not be null");
        if (tiles.length == 0 || tiles[0] == null || tiles[0].length == 0) {
            throw new IllegalArgumentException("Map dimensions must be positive.");
        }

        this.width = tiles.length;
        this.height = tiles[0].length;
        this.tiles = new Tile[width][height];

        for (int x = 0; x < width; x++) {
            if (tiles[x] == null || tiles[x].length != height) {
                throw new IllegalArgumentException("Map grid must be rectangular.");
            }
            for (int y = 0; y < height; y++) {
                this.tiles[x][y] = Objects.requireNonNull(
                    tiles[x][y], "Tile at (" + x + ", " + y + ") must not be null.");
            }
        }
    }

    /**
     * Checks whether the given coordinates lie inside the map bounds.
     *
     * @param x column index
     * @param y row index
     * @return {@code true} if within bounds, {@code false} otherwise
     */
    public boolean isInside(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    /**
     * Returns the tile at the specified coordinates.
     *
     * @param x column index
     * @param y row index
     * @return the {@link Tile} at {@code (x, y)}
     * @throws IndexOutOfBoundsException if coordinates are outside the map bounds
     */
    public Tile getTile(int x, int y) {
        if (!isInside(x, y)) {
            throw new IndexOutOfBoundsException(
                "Coordinates out of bounds: (" + x + ", " + y + ")");
        }
        return tiles[x][y];
    }

    /**
     * Computes the total gold income generated across all tiles on the map.
     * A {@code long}, because the sum of many large incomes may not fit in an {@code int}.
     *
     * @return total income per economic cycle
     */
    public long getTotalIncome() {
        long total = 0;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                total += tiles[x][y].getIncome();
            }
        }
        return total;
    }

    /**
     * Creates a map with the same grounds and no element on it. This map is not changed.
     *
     * @return a new, independent map of the same size
     */
    public GameMap copyGrounds() {
        Tile[][] copy = new Tile[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                copy[x][y] = new Tile(tiles[x][y].getGround());
            }
        }
        return new GameMap(copy);
    }

    /**
     * Returns the map width in tiles.
     *
     * @return number of columns
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the map height in tiles.
     *
     * @return number of rows
     */
    public int getHeight() {
        return height;
    }
}

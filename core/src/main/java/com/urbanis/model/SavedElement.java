package com.urbanis.model;

/**
 * An element placed on the map, as kept in a {@link GameSave}: its tile and its identifier.
 * Its price, income and placement rules are not kept, because they come from Tiled.
 */
public final class SavedElement {
    private final int x;
    private final int y;
    private final String id;

    /**
     * Creates a saved element. Whether it fits the map is only known when the game is restored.
     *
     * @param x  the column of the tile
     * @param y  the row of the tile
     * @param id the identifier of the element, as defined in Tiled
     * @throws IllegalArgumentException if {@code id} is {@code null} or blank
     */
    public SavedElement(int x, int y, String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("The element at (" + x + ", " + y + ") has no id.");
        }
        this.x = x;
        this.y = y;
        this.id = id;
    }

    /**
     * Returns the column of the tile where this element is placed.
     *
     * @return the column coordinate
     */
    public int getX() {
        return x;
    }

    /**
     * Returns the row of the tile where this element is placed.
     *
     * @return the row coordinate
     */
    public int getY() {
        return y;
    }

    /**
     * Returns the identifier of the saved element.
     *
     * @return the element identifier
     */
    public String getId() {
        return id;
    }
}

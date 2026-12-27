package com.urbanis.view;

import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Vector2;

import java.util.Objects;

/**
 * Converts between isometric grid coordinates {@code (gridX, gridY)} and
 * LibGDX world coordinates {@code (worldX, worldY)} (Y-axis pointing up).
 * <p>
 * Used by {@link IsometricMapView} both to draw the map and to find the tile under a click,
 * so that they always use the exact same projection math. Pure calculation class: testable
 * with JUnit without starting LibGDX.
 * <p>
 * Convention: tile {@code (0, 0)} is at the top, centered on {@code (0, 0)};
 * increasing {@code gridX} moves down-right and increasing {@code gridY} moves down-left.
 */
public final class IsometricProjection {
    private final int tileWidth;
    private final int tileHeight;
    private final float halfWidth;
    private final float halfHeight;

    /**
     * Creates a projection helper for isometric diamond tiles.
     *
     * @param tileWidth  width of the logical tile diamond in pixels (greater than 0)
     * @param tileHeight height of the logical tile diamond in pixels (greater than 0)
     * @throws IllegalArgumentException if {@code tileWidth} or {@code tileHeight} is not positive
     */
    public IsometricProjection(int tileWidth, int tileHeight) {
        if (tileWidth <= 0) {
            throw new IllegalArgumentException("tileWidth must be positive, got: " + tileWidth);
        }
        if (tileHeight <= 0) {
            throw new IllegalArgumentException("tileHeight must be positive, got: " + tileHeight);
        }
        this.tileWidth = tileWidth;
        this.tileHeight = tileHeight;
        this.halfWidth = tileWidth / 2f;
        this.halfHeight = tileHeight / 2f;
    }

    /**
     * Converts grid coordinates into a new {@link Vector2} holding the bottom-left
     * world position of the logical tile diamond bounding box.
     *
     * @param gridX column index in the map grid
     * @param gridY row index in the map grid
     * @return bottom-left corner {@code (x, y)} in world coordinates
     */
    public Vector2 gridToWorld(int gridX, int gridY) {
        return gridToWorld(gridX, gridY, new Vector2());
    }

    /**
     * Converts grid coordinates into the bottom-left world position of the logical
     * tile diamond bounding box, storing the result in {@code out} to avoid
     * allocating an object per tile during rendering.
     *
     * @param gridX column index in the map grid
     * @param gridY row index in the map grid
     * @param out   vector to populate and return
     * @return {@code out}, updated with the bottom-left corner {@code (x, y)}
     * @throws NullPointerException if {@code out} is {@code null}
     */
    public Vector2 gridToWorld(int gridX, int gridY, Vector2 out) {
        Objects.requireNonNull(out, "out must not be null");
        float worldX = (gridX - gridY - 1) * halfWidth;
        float worldY = -(gridX + gridY + 1) * halfHeight;
        return out.set(worldX, worldY);
    }

    /**
     * Converts LibGDX world coordinates (after {@code camera.unproject(...)})
     * into the grid coordinates of the logical tile diamond containing that point.
     *
     * @param worldX horizontal position in world coordinates
     * @param worldY vertical position in world coordinates (Y-up)
     * @return grid coordinates {@code (x, y)}; may be outside map bounds
     */
    public GridPoint2 worldToGrid(float worldX, float worldY) {
        double normX = worldX / halfWidth;
        double normY = -worldY / halfHeight;
        int gridX = (int) Math.floor((normX + normY) * 0.5 + 0.5);
        int gridY = (int) Math.floor((normY - normX) * 0.5 + 0.5);
        return new GridPoint2(gridX, gridY);
    }

    /**
     * Returns the width of the logical tile diamond in pixels.
     *
     * @return tile width, greater than 0
     */
    public int getTileWidth() {
        return tileWidth;
    }

    /**
     * Returns the height of the logical tile diamond in pixels.
     *
     * @return tile height, greater than 0
     */
    public int getTileHeight() {
        return tileHeight;
    }
}

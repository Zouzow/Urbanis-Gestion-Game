package com.urbanis.view;

import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link IsometricProjection} (runs without a LibGDX window).
 * <p>
 * Because {@code gridToWorld(int, int)} returns the bottom-left corner of the
 * tile bounding box, round-trip checks offset it by half a tile to target the
 * center of the logical diamond.
 */
public class IsometricProjectionTest {
    private final IsometricProjection projection = new IsometricProjection(64, 32);

    @Test
    void roundTripAtTileCenterAndInsideDiamondReturnsSameCell() {
        float halfW = projection.getTileWidth() / 2f;
        float halfH = projection.getTileHeight() / 2f;

        for (int x = 0; x < 10; x++) {
            for (int y = 0; y < 10; y++) {
                Vector2 bottomLeft = projection.gridToWorld(x, y);
                float centerX = bottomLeft.x + halfW;
                float centerY = bottomLeft.y + halfH;

                Assertions.assertEquals(new GridPoint2(x, y), projection.worldToGrid(centerX, centerY));
                // Points near the 4 diamond vertices, still strictly inside
                Assertions.assertEquals(new GridPoint2(x, y), projection.worldToGrid(centerX + 30f, centerY));
                Assertions.assertEquals(new GridPoint2(x, y), projection.worldToGrid(centerX - 30f, centerY));
                Assertions.assertEquals(new GridPoint2(x, y), projection.worldToGrid(centerX, centerY + 14f));
                Assertions.assertEquals(new GridPoint2(x, y), projection.worldToGrid(centerX, centerY - 14f));
            }
        }
    }

    @Test
    void rawBottomLeftCornerMapsToAdjacentTile() {
        // Bottom-left of (2, 3) is (-64, -96), which is the center of tile (2, 4).
        Vector2 bottomLeft = projection.gridToWorld(2, 3);
        Assertions.assertEquals(new GridPoint2(2, 4), projection.worldToGrid(bottomLeft.x, bottomLeft.y));
    }

    @Test
    void handCalculatedCasesMatchExpectedCoordinates() {
        // (0, 0): bottom-left = (-32, -16), center = (0, 0)
        Assertions.assertEquals(new Vector2(-32f, -16f), projection.gridToWorld(0, 0));
        Assertions.assertEquals(new GridPoint2(0, 0), projection.worldToGrid(0f, 0f));

        // (2, 3): bottom-left = ((2 - 3 - 1) * 32, -(2 + 3 + 1) * 16) = (-64, -96), center = (-32, -80)
        Assertions.assertEquals(new Vector2(-64f, -96f), projection.gridToWorld(2, 3));
        Assertions.assertEquals(new GridPoint2(2, 3), projection.worldToGrid(-32f, -80f));

        // (4, 1): bottom-left = ((4 - 1 - 1) * 32, -(4 + 1 + 1) * 16) = (64, -96), center = (96, -80)
        Assertions.assertEquals(new Vector2(64f, -96f), projection.gridToWorld(4, 1));
        Assertions.assertEquals(new GridPoint2(4, 1), projection.worldToGrid(96f, -80f));

        // Off-center point inside (2, 3): 10px above its center (-32, -80)
        Assertions.assertEquals(new GridPoint2(2, 3), projection.worldToGrid(-32f, -70f));
    }

    @Test
    void pointsOutsideMapReturnOutOfBoundsCoordinates() {
        // Above tile (0, 0) -> (-1, -1)
        Assertions.assertEquals(new GridPoint2(-1, -1), projection.worldToGrid(0f, 32f));
        // Left of tile (0, 0) -> (-1, 1)
        Assertions.assertEquals(new GridPoint2(-1, 1), projection.worldToGrid(-64f, 0f));
        // Right of tile (0, 0) -> (1, -1)
        Assertions.assertEquals(new GridPoint2(1, -1), projection.worldToGrid(64f, 0f));
        // Beyond a 10x10 map: center of (12, 15) = (-96, -432)
        Assertions.assertEquals(new GridPoint2(12, 15), projection.worldToGrid(-96f, -432f));
    }

    @Test
    void gridToWorldOverloadReusesProvidedVector() {
        Vector2 out = new Vector2();
        Vector2 returned = projection.gridToWorld(2, 3, out);

        Assertions.assertSame(out, returned);
        Assertions.assertEquals(new Vector2(-64f, -96f), out);
        Assertions.assertThrows(NullPointerException.class, () -> projection.gridToWorld(0, 0, null));
    }

    @Test
    void invalidTileDimensionsThrowIllegalArgumentException() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new IsometricProjection(0, 32));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new IsometricProjection(64, 0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new IsometricProjection(-64, 32));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new IsometricProjection(64, -32));
    }
}

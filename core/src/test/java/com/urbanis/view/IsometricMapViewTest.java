package com.urbanis.view;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.urbanis.HeadlessGdx;
import com.urbanis.model.GameModel;
import com.urbanis.model.GameSettings;
import com.urbanis.model.factory.PluggableFactory;
import com.urbanis.model.grid.GameMap;
import com.urbanis.model.grid.Tile;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

/**
 * Unit tests for {@link IsometricMapView} camera behavior (runs without a LibGDX window).
 * <p>
 * The map is a 10 by 10 grid of land tiles with 64 by 32 isometric projection.
 */
class IsometricMapViewTest {
    private final float tolerance = 0.001f;

    private IsometricMapView mapView;
    private OrthographicCamera camera;

    @BeforeEach
    void setUp() {
        new HeadlessGdx(1280, 720).install();

        Tile[][] tiles = new Tile[10][10];
        for (int x = 0; x < 10; x++) {
            for (int y = 0; y < 10; y++) {
                tiles[x][y] = new Tile("LAND");
            }
        }
        GameModel model = new GameModel(new GameMap(tiles), new PluggableFactory(),
            new GameSettings("Test", 100, 1f, 0));
        mapView = new IsometricMapView(model, Map.of("LAND", new TextureRegion()),
            new IsometricProjection(64, 32));
        camera = mapView.getCamera();
    }

    private void assertCameraAt(float expectedX, float expectedY) {
        Assertions.assertEquals(expectedX, camera.position.x, tolerance);
        Assertions.assertEquals(expectedY, camera.position.y, tolerance);
    }

    @Test
    void theCameraStartsAtTheCenterOfTheMap() {
        assertCameraAt(0f, -144f);
        Assertions.assertEquals(1f, camera.zoom, tolerance);
    }

    @Test
    void theCameraMovesByTheGivenOffset() {
        mapView.moveCamera(50f, -30f);

        assertCameraAt(50f, -174f);
    }

    @Test
    void theCameraMovesFurtherWhenZoomedOut() {
        mapView.zoomCamera(1f);
        mapView.moveCamera(50f, -30f);

        Assertions.assertEquals(2f, camera.zoom, tolerance);
        assertCameraAt(100f, -204f);
    }

    @Test
    void theZoomStaysBetweenItsLimits() {
        mapView.zoomCamera(10f);
        Assertions.assertEquals(2f, camera.zoom, tolerance);

        mapView.zoomCamera(-10f);
        Assertions.assertEquals(0.5f, camera.zoom, tolerance);
    }

    @Test
    void theCameraCannotLeaveTheMap() {
        mapView.moveCamera(10000f, 10000f);
        assertCameraAt(320f, 16f);

        mapView.moveCamera(-10000f, -10000f);
        assertCameraAt(-320f, -304f);
    }
}

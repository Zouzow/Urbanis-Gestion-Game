package com.urbanis.controller;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.GridPoint2;
import com.urbanis.HeadlessGdx;
import com.urbanis.model.GameModel;
import com.urbanis.model.GameSettings;
import com.urbanis.model.entity.NonIncomeElement;
import com.urbanis.model.factory.PluggableFactory;
import com.urbanis.model.grid.GameMap;
import com.urbanis.model.grid.Tile;
import com.urbanis.view.HudView;
import com.urbanis.view.IsometricMapView;
import com.urbanis.view.IsometricProjection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import com.badlogic.gdx.files.FileHandle;
import com.urbanis.storage.SaveFile;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

/**
 * Unit tests for {@link GameController}, with the real model and views but without a window.
 * <p>
 * The map is large enough to fill the screen, so there is always a tile behind the HUD.
 */
class GameControllerTest {
    private final int mapSize = 40;
    // A point of the only build button (bottom left), of the top bar, and of the map alone.
    private final GridPoint2 buttonPoint = new GridPoint2(60, 680);
    private final GridPoint2 topBarPoint = new GridPoint2(640, 18);
    private final GridPoint2 mapPoint = new GridPoint2(640, 360);

    private GameModel model;
    private IsometricMapView mapView;
    private HudView hud;
    private GameController controller;

    @TempDir Path tempDir;
    private SaveFile saveFile;

    @BeforeEach
    void setUp() {
        new HeadlessGdx(1280, 720).install();

        Tile[][] tiles = new Tile[mapSize][mapSize];
        for (int x = 0; x < mapSize; x++) {
            for (int y = 0; y < mapSize; y++) {
                tiles[x][y] = new Tile("LAND");
            }
        }
        PluggableFactory factory = new PluggableFactory();
        factory.addPrototype(new NonIncomeElement("TREE", 10, "LAND", "EMPTY"));
        model = new GameModel(new GameMap(tiles), factory, new GameSettings("Test", 100, 1f, 0));

        Map<String, TextureRegion> textures = Map.of("LAND", new TextureRegion(), "TREE", new TextureRegion());
        mapView = new IsometricMapView(model, textures, new IsometricProjection(64, 32));
        hud = new HudView(model, textures);

        saveFile = new SaveFile(new FileHandle(tempDir.resolve("test_save.json").toFile()));
        controller = new GameController(model, mapView, hud, saveFile);

    }

    @AfterEach
    void tearDown() {
        hud.dispose();
    }

    private GridPoint2 cellBehind(GridPoint2 screenPoint) {
        GridPoint2 cell = mapView.screenToGrid(screenPoint.x, screenPoint.y);
        Assertions.assertTrue(model.isInside(cell.x, cell.y), "The test needs a tile behind this point.");
        return cell;
    }

    private void click(GridPoint2 screenPoint, int button) {
        controller.touchDown(screenPoint.x, screenPoint.y, 0, button);
    }

    @Test
    void leftClickOnTheMapBuildsTheSelectedElement() {
        GridPoint2 cell = cellBehind(mapPoint);

        click(buttonPoint, Input.Buttons.LEFT);
        click(mapPoint, Input.Buttons.LEFT);

        Assertions.assertEquals("TREE", model.getElement(cell.x, cell.y, 2).getId());
        Assertions.assertEquals(90, model.getBalance());
    }

    @Test
    void aClickReachesTheTileDisplayedAtThisPoint() {
        // The center of the screen shows the top corner of tile (20, 20), which is 32 pixels high.
        Assertions.assertEquals(new GridPoint2(20, 20), mapView.screenToGrid(640, 376));
        // One tile to the right on screen is one column more and one row less.
        Assertions.assertEquals(new GridPoint2(21, 19), mapView.screenToGrid(704, 376));

        // Zoomed out twice, the same tile is only 16 pixels high.
        mapView.zoomCamera(1f);
        Assertions.assertEquals(new GridPoint2(20, 20), mapView.screenToGrid(640, 368));
        Assertions.assertEquals(new GridPoint2(21, 19), mapView.screenToGrid(672, 368));
    }

    @Test
    void clickingTheSelectedButtonAgainClearsTheSelection() {
        click(buttonPoint, Input.Buttons.LEFT);
        click(buttonPoint, Input.Buttons.LEFT);
        click(mapPoint, Input.Buttons.LEFT);

        Assertions.assertEquals(100, model.getBalance());
    }

    @Test
    void rightClickOnTheMapDestroysTheElement() {
        GridPoint2 cell = cellBehind(mapPoint);
        Assertions.assertTrue(model.construct(cell.x, cell.y, "TREE"));

        click(mapPoint, Input.Buttons.RIGHT);

        Assertions.assertNull(model.getElement(cell.x, cell.y, 2));
    }

    @Test
    void rightClickOnAButtonDoesNotDestroyTheElementBehindIt() {
        GridPoint2 cell = cellBehind(buttonPoint);
        Assertions.assertTrue(model.construct(cell.x, cell.y, "TREE"));

        click(buttonPoint, Input.Buttons.RIGHT);

        Assertions.assertNotNull(model.getElement(cell.x, cell.y, 2));
    }

    @Test
    void clicksOnTheTopBarDoNotReachTheMap() {
        GridPoint2 cell = cellBehind(topBarPoint);

        click(buttonPoint, Input.Buttons.LEFT);
        click(topBarPoint, Input.Buttons.LEFT);
        Assertions.assertNull(model.getElement(cell.x, cell.y, 2));

        Assertions.assertTrue(model.construct(cell.x, cell.y, "TREE"));
        click(topBarPoint, Input.Buttons.RIGHT);
        Assertions.assertNotNull(model.getElement(cell.x, cell.y, 2));
    }

    @Test
    void theMouseWheelZoomsTheMap() {
        Assertions.assertTrue(controller.scrolled(0f, 1f));
        Assertions.assertEquals(1.1f, mapView.getCamera().zoom, 0.001f);

        Assertions.assertTrue(controller.scrolled(0f, -1f));
        Assertions.assertEquals(1f, mapView.getCamera().zoom, 0.001f);

        Assertions.assertFalse(controller.scrolled(1f, 0f));
        Assertions.assertEquals(1f, mapView.getCamera().zoom, 0.001f);
    }

    @Test
    void f5SavesTheGameAndF9LoadsIt() {
        GridPoint2 cell = cellBehind(mapPoint);
        click(buttonPoint, Input.Buttons.LEFT);
        click(mapPoint, Input.Buttons.LEFT);
        Assertions.assertEquals(90, model.getBalance());

        Assertions.assertTrue(controller.keyDown(Input.Keys.F5));
        Assertions.assertEquals("Game saved.", hud.getStatusMessage());

        Assertions.assertTrue(controller.touchDown(mapPoint.x, mapPoint.y, 0, Input.Buttons.RIGHT));
        Assertions.assertNull(model.getElement(cell.x, cell.y, 2));

        Assertions.assertTrue(controller.keyDown(Input.Keys.F9));
        Assertions.assertEquals("Game loaded.", hud.getStatusMessage());
        Assertions.assertEquals("TREE", model.getElement(cell.x, cell.y, 2).getId());
        Assertions.assertEquals(90, model.getBalance());
    }

    @Test
    void aMissingOrDamagedSaveDoesNotChangeTheGame() {
        GridPoint2 cell = cellBehind(mapPoint);
        Assertions.assertTrue(model.construct(cell.x, cell.y, "TREE"));
        int balanceBefore = model.getBalance();

        Assertions.assertTrue(controller.keyDown(Input.Keys.F9));
        Assertions.assertEquals("No saved game for this map.", hud.getStatusMessage());
        Assertions.assertEquals(balanceBefore, model.getBalance());
        Assertions.assertEquals("TREE", model.getElement(cell.x, cell.y, 2).getId());

        FileHandle rawFile = new FileHandle(tempDir.resolve("test_save.json").toFile());
        rawFile.writeString("{broken", false, "UTF-8");

        Assertions.assertTrue(controller.keyDown(Input.Keys.F9));
        Assertions.assertTrue(hud.getStatusMessage().startsWith("The saved game cannot be read"));
        Assertions.assertEquals(balanceBefore, model.getBalance());
        Assertions.assertEquals("TREE", model.getElement(cell.x, cell.y, 2).getId());
    }

    @Test
    void theOtherKeysAreIgnored() {
        FileHandle rawFile = new FileHandle(tempDir.resolve("test_save.json").toFile());

        Assertions.assertFalse(controller.keyDown(Input.Keys.SPACE));
        Assertions.assertFalse(rawFile.exists());
    }
}

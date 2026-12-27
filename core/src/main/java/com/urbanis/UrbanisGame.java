package com.urbanis;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.urbanis.controller.GameController;
import com.urbanis.loader.MapLoadResult;
import com.urbanis.loader.TiledMapLoader;
import com.urbanis.model.GameModel;
import com.urbanis.storage.SaveFile;
import com.urbanis.view.HudView;
import com.urbanis.view.IsometricMapView;
import com.urbanis.view.IsometricProjection;
import java.util.Objects;

/**
 * Entry point of the game shared by all platforms: assembles the model, the views and the
 * controller, then runs the game loop.
 * <p>
 * It is the only class that knows every part of the game. The map to play is chosen when the
 * game is launched, so a new map made in Tiled can be played without changing the Java code.
 */
public class UrbanisGame extends ApplicationAdapter {
    private final String mapPath;
    private final String groundLayerName;
    private final String infrastructureLayerName;
    private final String constructionLayerName;
    // LibGDX objects can only be created once the window exists, in create(), not in the constructor.
    private MapLoadResult mapData;
    private GameModel model;
    private SpriteBatch batch;
    private IsometricMapView mapView;
    private HudView hud;
    private GameController controller;

    /**
     * Creates the game for the given map. Nothing is loaded until LibGDX calls {@link #create()}.
     *
     * @param mapPath path of the {@code .tmx} map, relative to the {@code assets} folder
     *                (for example {@code "maps/first_map.tmx"})
     * @throws NullPointerException if {@code mapPath} is {@code null}
     */
    public UrbanisGame(String mapPath) {
        this.mapPath = Objects.requireNonNull(mapPath, "mapPath must not be null");
        this.groundLayerName = "ground";
        this.infrastructureLayerName = "infrastructure";
        this.constructionLayerName = "construction";
    }

    /**
     * Loads the map, then creates and links the model, the views and the controller.
     * The views are registered as observers of the model here, not by themselves.
     *
     * @throws IllegalArgumentException if the map is missing or invalid; the message says what to fix
     * @throws IllegalStateException    if the map file exists but cannot be read by LibGDX
     */
    @Override
    public void create() {
        mapData = new TiledMapLoader().load(mapPath, groundLayerName, infrastructureLayerName, constructionLayerName);
        model = new GameModel(mapData.getGameMap(), mapData.getFactory(), mapData.getSettings());

        batch = new SpriteBatch();
        IsometricProjection projection = new IsometricProjection(mapData.getTileWidth(), mapData.getTileHeight());
        mapView = new IsometricMapView(model, mapData.getTextures(), projection);
        hud = new HudView(model, mapData.getTextures());
        model.addObserver(mapView);
        model.addObserver(hud);

        FileHandle mapHandle = Gdx.files.internal(mapPath);
        FileHandle saveHandle = Gdx.files.local("saves/" + mapHandle.nameWithoutExtension() + ".json");
        SaveFile saveFile = new SaveFile(saveHandle);
        controller = new GameController(model, mapView, hud, saveFile);
        Gdx.input.setInputProcessor(controller);
    }

    /**
     * Advances the time of the game and moves the camera, then draws the map and the HUD over it.
     * Time comes first so that income paid during this frame is already displayed.
     */
    @Override
    public void render() {
        float deltaSeconds = Gdx.graphics.getDeltaTime();
        model.advanceTime(deltaSeconds);
        controller.update(deltaSeconds);
        ScreenUtils.clear(0.07f, 0.08f, 0.11f, 1f);
        mapView.render(batch);
        hud.render(batch);
    }

    @Override
    public void resize(int width, int height) {
        mapView.resize(width, height);
        hud.resize(width, height);
    }

    /**
     * Releases the HUD, the sprite batch, then the map and its textures, which are used by
     * the other two and must therefore be released last.
     */
    @Override
    public void dispose() {
        hud.dispose();
        batch.dispose();
        mapData.dispose();
    }
}

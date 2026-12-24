package com.urbanis.loader;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.utils.Disposable;
import com.urbanis.model.GameSettings;
import com.urbanis.model.factory.PluggableFactory;
import com.urbanis.model.grid.GameMap;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable result returned after loading a Tiled (.tmx) map.
 * Keeps the underlying {@link TiledMap} encapsulated so GPU textures stay alive
 * until {@link #dispose()} is called when the game shuts down.
 */
public final class MapLoadResult implements Disposable {

    private final GameMap gameMap;
    private final PluggableFactory factory;
    private final GameSettings settings;
    private final Map<String, TextureRegion> textures;
    private final int tileWidth;
    private final int tileHeight;
    private final TiledMap tiledMap;

    /**
     * Creates a new map load result.
     *
     * @param gameMap    initialized domain map grid
     * @param factory    factory populated with element prototypes from tilesets
     * @param settings   game settings loaded from map properties
     * @param textures   map of ground/element IDs to their texture regions
     * @param tileWidth  width of a single tile in pixels
     * @param tileHeight height of a single tile in pixels
     * @param tiledMap   underlying LibGDX map owning the loaded textures
     * @throws NullPointerException     if an object argument is {@code null}
     * @throws IllegalArgumentException if {@code tileWidth} or {@code tileHeight} is not positive
     */
    public MapLoadResult(
        GameMap gameMap,
        PluggableFactory factory,
        GameSettings settings,
        Map<String, TextureRegion> textures,
        int tileWidth,
        int tileHeight,
        TiledMap tiledMap
    ) {
        this.gameMap = Objects.requireNonNull(gameMap, "gameMap must not be null.");
        this.factory = Objects.requireNonNull(factory, "factory must not be null.");
        this.settings = Objects.requireNonNull(settings, "settings must not be null.");
        this.textures = Map.copyOf(Objects.requireNonNull(textures, "textures must not be null."));
        this.tiledMap = Objects.requireNonNull(tiledMap, "tiledMap must not be null.");
        if (tileWidth <= 0 || tileHeight <= 0) {
            throw new IllegalArgumentException("Tile dimensions must be positive.");
        }
        this.tileWidth = tileWidth;
        this.tileHeight = tileHeight;
    }

    /**
     * Returns the loaded game map.
     *
     * @return the {@link GameMap} instance
     */
    public GameMap getGameMap() {
        return gameMap;
    }

    /**
     * Returns the factory populated with the map's element prototypes.
     *
     * @return the {@link PluggableFactory} instance
     */
    public PluggableFactory getFactory() {
        return factory;
    }

    /**
     * Returns the game settings loaded from the map properties.
     *
     * @return the {@link GameSettings} instance
     */
    public GameSettings getSettings() {
        return settings;
    }

    /**
     * Returns the texture of each ground and each element, keyed by its identifier.
     *
     * @return a read-only map of the textures
     */
    public Map<String, TextureRegion> getTextures() {
        return textures;
    }

    /**
     * Returns the width of a tile in pixels.
     *
     * @return the tile width in pixels
     */
    public int getTileWidth() {
        return tileWidth;
    }

    /**
     * Returns the height of a tile in pixels.
     *
     * @return the tile height in pixels
     */
    public int getTileHeight() {
        return tileHeight;
    }

    /**
     * Releases the underlying {@link TiledMap} and its GPU textures.
     */
    @Override
    public void dispose() {
        tiledMap.dispose();
    }
}

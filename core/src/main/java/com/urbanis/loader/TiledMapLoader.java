package com.urbanis.loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TiledMapTileSet;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.urbanis.model.entity.IncomeElement;
import com.urbanis.model.entity.Infrastructure;
import com.urbanis.model.entity.NonIncomeElement;
import com.urbanis.model.entity.PlaceableElement;
import com.urbanis.model.factory.PluggableFactory;
import com.urbanis.model.grid.GameMap;
import com.urbanis.model.grid.Tile;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Loads isometric Tiled (.tmx) maps and converts them into a {@link MapLoadResult}
 * containing the domain {@link GameMap}, a populated {@link PluggableFactory},
 * textures, and tile dimensions.
 */
public final class TiledMapLoader {

    private final String defaultGround;
    private final TmxMapLoader tmxMapLoader;
    private final TmxMapLoader.Parameters parameters;

    /**
     * Creates a loader configured with nearest-neighbor filtering and no mipmaps.
     */
    public TiledMapLoader() {
        this.defaultGround = "WATER";
        this.tmxMapLoader = new TmxMapLoader();
        this.parameters = new TmxMapLoader.Parameters();
        this.parameters.textureMinFilter = TextureFilter.Nearest;
        this.parameters.textureMagFilter = TextureFilter.Nearest;
        this.parameters.generateMipMaps = false;
    }

    /**
     * Loads a .tmx map from {@code assets/} and builds the game map, factory, and textures.
     *
     * @param filePath        relative path from {@code assets/} (e.g., {@code "maps/first_test.tmx"})
     * @param groundLayerName name of the ground layer (layer 0) in Tiled
     * @return a {@link MapLoadResult} ready to wire into the model, view, and controller
     * @throws IllegalArgumentException if the path, layer, or tile definitions are invalid
     */
    public MapLoadResult load(String filePath, String groundLayerName) {
        TiledMap tiledMap = loadRawMap(filePath);
        try {
            PluggableFactory factory = new PluggableFactory();
            Map<String, TextureRegion> textures = new HashMap<>();
            Set<String> availableGrounds = new HashSet<>();

            parseTilesets(tiledMap, factory, textures, availableGrounds);

            TiledMapTileLayer groundLayer = resolveTileLayer(tiledMap, groundLayerName);
            GameMap gameMap = buildGameMap(groundLayer, availableGrounds);
            validatePrototypeGrounds(factory, availableGrounds);

            int tileWidth = (int) groundLayer.getTileWidth();
            int tileHeight = (int) groundLayer.getTileHeight();

            return new MapLoadResult(gameMap, factory, textures, tileWidth, tileHeight, tiledMap);
        } catch (RuntimeException e) {
            tiledMap.dispose();
            throw e;
        }
    }

    /**
     * Loads the raw {@link TiledMap} with pixel-art filtering.
     */
    private TiledMap loadRawMap(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Map file path cannot be null or blank.");
        }
        if (!Gdx.files.internal(filePath).exists()) {
            throw new IllegalArgumentException("Map file not found in assets/: " + filePath);
        }
        try {
            return tmxMapLoader.load(filePath, parameters);
        } catch (GdxRuntimeException e) {
            throw new IllegalStateException("Failed to load Tiled map: " + filePath, e);
        }
    }

    /**
     * Retrieves the named layer and ensures it is a {@link TiledMapTileLayer}.
     */
    private TiledMapTileLayer resolveTileLayer(TiledMap tiledMap, String groundLayerName) {
        Objects.requireNonNull(groundLayerName, "Ground layer name cannot be null.");
        MapLayer rawLayer = tiledMap.getLayers().get(groundLayerName);
        if (rawLayer == null) {
            throw new IllegalArgumentException("Tile layer not found: " + groundLayerName);
        }
        try {
            return (TiledMapTileLayer) rawLayer;
        } catch (ClassCastException e) {
            throw new IllegalArgumentException(
                "Layer is not a tile layer: " + groundLayerName, e);
        }
    }

    /**
     * Extracts textures, ground identifiers, and registers prototypes into the factory.
     */
    private void parseTilesets(
        TiledMap tiledMap,
        PluggableFactory factory,
        Map<String, TextureRegion> textures,
        Set<String> availableGrounds
    ) {
        for (TiledMapTileSet tileSet : tiledMap.getTileSets()) {
            for (TiledMapTile tile : tileSet) {
                MapProperties props = tile.getProperties();
                String id = resolveId(props);
                if (id == null) {
                    continue;
                }

                TextureRegion region = tile.getTextureRegion();
                if (region != null) {
                    textures.putIfAbsent(id, region);
                }

                Integer layer = props.get("layer", Integer.class);
                if (layer == null) {
                    continue;
                }
                if (layer == 0) {
                    availableGrounds.add(id);
                    continue;
                }

                PlaceableElement prototype = createPrototype(id, layer, props);
                factory.addPrototype(prototype);
            }
        }
    }

    /**
     * Instantiates the appropriate {@link PlaceableElement} subclass from tile properties.
     */
    private PlaceableElement createPrototype(String id, int layer, MapProperties props) {
        int price = props.get("price", 0, Integer.class);
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative for element: " + id);
        }

        String requiredGround = requireNonBlank(
            props.get("requiredGround", String.class), id, "requiredGround");

        if (layer == 1) {
            return new Infrastructure(id, price, requiredGround);
        }

        if (layer == 2) {
            String requiredInfra = requireNonBlank(
                props.get("requiredInfra", String.class), id, "requiredInfra");
            int income = props.get("income", 0, Integer.class);
            if (income > 0) {
                return new IncomeElement(id, price, requiredGround, requiredInfra, income);
            }
            if (income == 0) {
                return new NonIncomeElement(id, price, requiredGround, requiredInfra);
            }
            throw new IllegalArgumentException("Income cannot be negative for element: " + id);
        }

        throw new IllegalArgumentException(
            "Invalid target layer (" + layer + ") for element: " + id);
    }

    /**
     * Builds the domain {@link GameMap} from the ground layer, filling empty cells with default water.
     */
    private GameMap buildGameMap(
        TiledMapTileLayer layer,
        Set<String> availableGrounds
    ) {
        int width = layer.getWidth();
        int height = layer.getHeight();
        Tile[][] tiles = new Tile[width][height];

        availableGrounds.add(defaultGround);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                TiledMapTileLayer.Cell cell = layer.getCell(x, y);
                String ground = defaultGround;
                if (cell != null && cell.getTile() != null) {
                    String cellId = resolveId(cell.getTile().getProperties());
                    if (cellId != null) {
                        ground = cellId;
                    }
                }
                tiles[x][y] = new Tile(ground);
                availableGrounds.add(ground);
            }
        }

        return new GameMap(tiles);
    }

    /**
     * Ensures every prototype references a ground type that exists in the loaded map/tilesets.
     */
    private void validatePrototypeGrounds(
        PluggableFactory factory,
        Set<String> availableGrounds
    ) {
        for (PlaceableElement element : factory.getPrototypes()) {
            String requiredGround = element.getRequiredGround();
            if (!availableGrounds.contains(requiredGround)) {
                throw new IllegalArgumentException(
                    "Element '" + element.getId() + "' requires unknown ground: " + requiredGround);
            }
        }
    }

    /**
     * Resolves a tile identifier from custom {@code "id"}, or Tiled {@code "type"}/{@code "class"}.
     */
    private String resolveId(MapProperties props) {
        String id = props.get("id", String.class);
        if (id != null && !id.isBlank()) {
            return id.trim();
        }
        String type = props.get("type", String.class);
        if (type != null && !type.isBlank()) {
            return type.trim();
        }
        String cls = props.get("class", String.class);
        if (cls != null && !cls.isBlank()) {
            return cls.trim();
        }
        return null;
    }

    /**
     * Ensures a required string property is present and non-blank.
     */
    private String requireNonBlank(String value, String elementId, String propertyName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                "Missing required property '" + propertyName + "' on element: " + elementId);
        }
        return value.trim();
    }
}

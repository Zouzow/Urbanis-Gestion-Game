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
import com.urbanis.model.GameSettings;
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
 * {@link GameSettings}, textures, and tile dimensions.
 */
public final class TiledMapLoader {

    private final TmxMapLoader tmxMapLoader;
    private final TmxMapLoader.Parameters parameters;

    /**
     * Creates a loader configured with nearest-neighbor filtering and no mipmaps.
     */
    public TiledMapLoader() {
        this.tmxMapLoader = new TmxMapLoader();
        this.parameters = new TmxMapLoader.Parameters();
        this.parameters.textureMinFilter = TextureFilter.Nearest;
        this.parameters.textureMagFilter = TextureFilter.Nearest;
        this.parameters.generateMipMaps = false;
    }

    /**
     * Loads a .tmx map from {@code assets/} and builds the game map, factory, settings, and textures.
     *
     * @param filePath        relative path from {@code assets/} (e.g., {@code "maps/first_test.tmx"})
     * @param groundLayerName name of the ground layer (layer 0) in Tiled
     * @return a {@link MapLoadResult} ready to wire into the model, view, and controller
     * @throws IllegalArgumentException if the path, layer, map properties, or tile definitions are invalid
     */
    public MapLoadResult load(String filePath, String groundLayerName) {
        TiledMap tiledMap = loadRawMap(filePath);
        try {
            GameSettings settings = parseGameSettings(tiledMap.getProperties());
            PluggableFactory factory = new PluggableFactory();
            Map<String, TextureRegion> textures = new HashMap<>();
            Set<String> availableGrounds = new HashSet<>();
            Set<String> availableInfras = new HashSet<>();

            parseTilesets(tiledMap, factory, textures, availableGrounds, availableInfras);

            TiledMapTileLayer groundLayer = resolveTileLayer(tiledMap, groundLayerName);
            GameMap gameMap = buildGameMap(groundLayer, groundLayerName, availableGrounds);
            validatePrototypeRequirements(factory, availableGrounds, availableInfras);

            int tileWidth = (int) groundLayer.getTileWidth();
            int tileHeight = (int) groundLayer.getTileHeight();

            return new MapLoadResult(
                gameMap, factory, settings, textures, tileWidth, tileHeight, tiledMap);
        } catch (RuntimeException e) {
            tiledMap.dispose();
            throw e;
        }
    }

    /**
     * Reads and builds {@link GameSettings} from the map-level properties in Tiled.
     */
    private GameSettings parseGameSettings(MapProperties mapProps) {
        return new GameSettings(
            requireMapProperty(mapProps, "mapName", String.class),
            requireMapProperty(mapProps, "startingBalance", Integer.class),
            requireMapProperty(mapProps, "incomeInterval", Float.class),
            requireMapProperty(mapProps, "goalBalance", Integer.class)
        );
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
        if (!TiledMapTileLayer.class.isInstance(rawLayer)) {
            throw new IllegalArgumentException("Layer is not a tile layer: " + groundLayerName);
        }
        return TiledMapTileLayer.class.cast(rawLayer);
    }

    /**
     * Extracts textures, ground/infrastructure identifiers, and registers prototypes into the factory.
     */
    private void parseTilesets(
        TiledMap tiledMap,
        PluggableFactory factory,
        Map<String, TextureRegion> textures,
        Set<String> availableGrounds,
        Set<String> availableInfras
    ) {
        for (TiledMapTileSet tileSet : tiledMap.getTileSets()) {
            String tilesetName = tileSet.getName();
            for (TiledMapTile tile : tileSet) {
                MapProperties props = tile.getProperties();
                String id = resolveId(props);
                Integer layer = props.get("layer", Integer.class);

                if (id == null && layer == null) {
                    continue;
                }
                if (id == null) {
                    throw new IllegalArgumentException(
                        "Tile " + tile.getId() + " in tileset '" + tilesetName
                            + "' has a 'layer' property but is missing 'id'.");
                }
                if (layer == null) {
                    throw new IllegalArgumentException(
                        "Tile " + tile.getId() + " ('" + id + "') in tileset '" + tilesetName
                            + "' is missing required property 'layer'.");
                }

                TextureRegion region = tile.getTextureRegion();
                if (region != null) {
                    textures.putIfAbsent(id, region);
                }

                if (layer == 0) {
                    availableGrounds.add(id);
                    continue;
                }

                PlaceableElement prototype = createPrototype(id, layer, tile.getId(), tilesetName, props);
                factory.addPrototype(prototype);
                if (layer == 1) {
                    availableInfras.add(id);
                }
            }
        }
    }

    /**
     * Instantiates the appropriate {@link PlaceableElement} subclass from tile properties.
     */
    private PlaceableElement createPrototype(
        String id,
        int layer,
        int tileId,
        String tilesetName,
        MapProperties props
    ) {
        Integer price = props.get("price", Integer.class);
        if (price == null) {
            throw new IllegalArgumentException(
                "Missing required property 'price' on tile " + tileId
                    + " ('" + id + "') in tileset '" + tilesetName + "'.");
        }

        String requiredGround = requireNonBlank(
            props.get("requiredGround", String.class), id, "requiredGround", tileId, tilesetName);

        if (layer == 1) {
            return new Infrastructure(id, price, requiredGround);
        }

        if (layer == 2) {
            String requiredInfra = requireNonBlank(
                props.get("requiredInfra", String.class), id, "requiredInfra", tileId, tilesetName);
            int income = props.get("income", 0, Integer.class);
            if (income > 0) {
                return new IncomeElement(id, price, requiredGround, requiredInfra, income);
            }
            if (income == 0) {
                return new NonIncomeElement(id, price, requiredGround, requiredInfra);
            }
            return new IncomeElement(id, price, requiredGround, requiredInfra, income);
        }

        throw new IllegalArgumentException(
            "Invalid target layer (" + layer + ") on tile " + tileId
                + " ('" + id + "') in tileset '" + tilesetName + "'.");
    }

    /**
     * Builds the domain {@link GameMap} from the ground layer.
     * Flips the Y axis because LibGDX counts {@code y = 0} from the bottom,
     * whereas Tiled and {@code IsometricProjection} count {@code y = 0} from the top.
     * Throws if any cell is empty or its tile lacks an identifier.
     */
    private GameMap buildGameMap(
        TiledMapTileLayer layer,
        String groundLayerName,
        Set<String> availableGrounds
    ) {
        int width = layer.getWidth();
        int height = layer.getHeight();
        Tile[][] tiles = new Tile[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int tiledY = height - 1 - y;
                TiledMapTileLayer.Cell cell = layer.getCell(x, tiledY);
                if (cell == null || cell.getTile() == null) {
                    throw new IllegalArgumentException(
                        "Ground layer '" + groundLayerName + "' cell (" + x + ", " + y + ") is empty.");
                }
                String ground = resolveId(cell.getTile().getProperties());
                if (ground == null) {
                    throw new IllegalArgumentException(
                        "Ground layer '" + groundLayerName + "' cell (" + x + ", " + y
                            + ") has a tile without an 'id' property.");
                }
                tiles[x][y] = new Tile(ground);
                availableGrounds.add(ground);
            }
        }

        return new GameMap(tiles);
    }

    /**
     * Ensures every prototype references a ground and infrastructure that exist in the loaded map/tilesets.
     */
    private void validatePrototypeRequirements(
        PluggableFactory factory,
        Set<String> availableGrounds,
        Set<String> availableInfras
    ) {
        for (PlaceableElement element : factory.getPrototypes()) {
            String requiredGround = element.getRequiredGround();
            if (!availableGrounds.contains(requiredGround)) {
                throw new IllegalArgumentException(
                    "Element '" + element.getId() + "' requires unknown ground: " + requiredGround);
            }
            String requiredInfra = element.getRequiredInfra();
            if (!"EMPTY".equals(requiredInfra) && !availableInfras.contains(requiredInfra)) {
                throw new IllegalArgumentException(
                    "Element '" + element.getId() + "' requires unknown infrastructure: " + requiredInfra);
            }
        }
    }

    /**
     * Reads a required map-level property with type checking.
     */
    private <T> T requireMapProperty(MapProperties props, String name, Class<T> type) {
        T value = props.get(name, type);
        if (value == null) {
            throw new IllegalArgumentException(
                "Missing map property '" + name + "' (Map > Map Properties in Tiled).");
        }
        return value;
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
    private String requireNonBlank(
        String value,
        String elementId,
        String propertyName,
        int tileId,
        String tilesetName
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                "Missing required property '" + propertyName + "' on tile " + tileId
                    + " ('" + elementId + "') in tileset '" + tilesetName + "'.");
        }
        return value.trim();
    }
}

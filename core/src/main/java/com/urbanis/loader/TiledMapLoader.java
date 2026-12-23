package com.urbanis.loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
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

    public TiledMapLoader() {
        this.tmxMapLoader = new TmxMapLoader();
        this.parameters = new TmxMapLoader.Parameters();
        this.parameters.textureMinFilter = TextureFilter.Nearest;
        this.parameters.textureMagFilter = TextureFilter.Nearest;
        this.parameters.generateMipMaps = false;
    }

    /**
     * Loads only the ground layer (compatibility with existing tests).
     */
    public MapLoadResult load(String filePath, String groundLayerName) {
        return load(filePath, groundLayerName, null, null);
    }

    /**
     * Loads a .tmx map with its ground layer and, if present, its optional layers 1 and 2.
     */
    public MapLoadResult load(
        String filePath,
        String groundLayerName,
        String infraLayerName,
        String constructionLayerName
    ) {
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

            // Required order: layer 1 before layer 2 to validate placement prerequisites (canPlace).
            populateLayer(tiledMap, gameMap, factory, infraLayerName, 1);
            populateLayer(tiledMap, gameMap, factory, constructionLayerName, 2);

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
     * Populates an optional layer (1 or 2) of the GameMap from a Tiled layer.
     */
    private void populateLayer(
        TiledMap tiledMap,
        GameMap gameMap,
        PluggableFactory factory,
        String layerName,
        int expectedLayer
    ) {
        if (layerName == null || layerName.isBlank()) {
            return;
        }

        TiledMapTileLayer tiledLayer = findOptionalTileLayer(tiledMap, layerName);
        if (tiledLayer == null) {
            return;
        }

        int width = gameMap.getWidth();
        int height = gameMap.getHeight();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int tiledY = height - 1 - y;
                TiledMapTileLayer.Cell cell = tiledLayer.getCell(x, tiledY);
                if (cell == null || cell.getTile() == null) {
                    continue;
                }

                MapProperties props = cell.getTile().getProperties();
                String id = resolveId(props);
                if (id == null) {
                    throw new IllegalArgumentException(
                        "Cell (" + x + ", " + y + ") of layer '" + layerName
                            + "': tile is missing the 'id' property.");
                }

                int tileLayer = readInt(props, "layer", "cell (" + x + ", " + y + ") of layer '" + layerName + "'");
                if (tileLayer != expectedLayer) {
                    throw new IllegalArgumentException(
                        "Cell (" + x + ", " + y + ") of layer '" + layerName
                            + "': '" + id + "' belongs to layer " + tileLayer
                            + " (expected layer " + expectedLayer + ").");
                }

                PlaceableElement element = factory.build(id);
                Tile tile = gameMap.getTile(x, y);
                if (!tile.canPlace(element)) {
                    throw new IllegalArgumentException(
                        "Cell (" + x + ", " + y + ") of layer '" + layerName
                            + "': cannot place '" + id + "' here (prerequisites not met).");
                }
                tile.place(element);
            }
        }
    }

    private TiledMapTileLayer findOptionalTileLayer(TiledMap tiledMap, String layerName) {
        for (TiledMapTileLayer layer : tiledMap.getLayers().getByType(TiledMapTileLayer.class)) {
            if (layerName.equals(layer.getName())) {
                return layer;
            }
        }
        return null;
    }

    private GameSettings parseGameSettings(MapProperties mapProps) {
        return new GameSettings(
            requireMapString(mapProps, "mapName"),
            readInt(mapProps, "startingBalance", "map properties"),
            readFloat(mapProps, "incomeInterval", "map properties"),
            readInt(mapProps, "goalBalance", "map properties")
        );
    }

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

    private TiledMapTileLayer resolveTileLayer(TiledMap tiledMap, String groundLayerName) {
        Objects.requireNonNull(groundLayerName, "Ground layer name cannot be null.");
        for (TiledMapTileLayer layer : tiledMap.getLayers().getByType(TiledMapTileLayer.class)) {
            if (groundLayerName.equals(layer.getName())) {
                return layer;
            }
        }
        throw new IllegalArgumentException("Tile layer not found: " + groundLayerName);
    }

    private void parseTilesets(
        TiledMap tiledMap,
        PluggableFactory factory,
        Map<String, TextureRegion> textures,
        Set<String> availableGrounds,
        Set<String> availableInfras
    ) {
        List<TiledMapTile> sortedTiles = new ArrayList<>();
        for (TiledMapTileSet tileSet : tiledMap.getTileSets()) {
            for (TiledMapTile tile : tileSet) {
                sortedTiles.add(tile);
            }
        }
        sortedTiles.sort(Comparator.comparingInt(TiledMapTile::getId));

        for (TiledMapTile tile : sortedTiles) {
            MapProperties props = tile.getProperties();
            String id = resolveId(props);
            boolean hasLayer = props.containsKey("layer");

            if (id == null && !hasLayer) {
                continue;
            }
            if (id == null) {
                throw new IllegalArgumentException(
                    "Tile " + tile.getId() + " defines the 'layer' property but is missing 'id'.");
            }
            if (!hasLayer) {
                throw new IllegalArgumentException(
                    "Tile " + tile.getId() + " ('" + id + "') must define the 'layer' property.");
            }

            int layer = readInt(props, "layer", "tile " + tile.getId() + " (" + id + ")");

            TextureRegion region = tile.getTextureRegion();
            if (region != null) {
                textures.putIfAbsent(id, region);
            }

            if (layer == 0) {
                availableGrounds.add(id);
                continue;
            }

            PlaceableElement prototype = createPrototype(id, layer, tile.getId(), props);
            factory.addPrototype(prototype);
            if (layer == 1) {
                availableInfras.add(id);
            }
        }
    }

    private PlaceableElement createPrototype(
        String id,
        int layer,
        int tileId,
        MapProperties props
    ) {
        String context = "tile " + tileId + " (" + id + ")";
        int price = readInt(props, "price", context);
        String requiredGround = requireNonBlank(
            props.get("requiredGround", String.class), id, "requiredGround", tileId);

        if (layer == 1) {
            return new Infrastructure(id, price, requiredGround);
        }

        if (layer == 2) {
            String requiredInfra = requireNonBlank(
                props.get("requiredInfra", String.class), id, "requiredInfra", tileId);
            int income = props.containsKey("income")
                ? readInt(props, "income", context)
                : 0;
            if (income == 0) {
                return new NonIncomeElement(id, price, requiredGround, requiredInfra);
            }
            return new IncomeElement(id, price, requiredGround, requiredInfra, income);
        }

        throw new IllegalArgumentException(
            "Invalid target layer (" + layer + ") on " + context + ".");
    }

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
                        "Cell (" + x + ", " + y + ") of layer '" + groundLayerName + "' is empty.");
                }
                String ground = resolveId(cell.getTile().getProperties());
                if (ground == null) {
                    throw new IllegalArgumentException(
                        "Cell (" + x + ", " + y + ") of layer '" + groundLayerName
                            + "' contains a tile without an 'id' property.");
                }
                if (!availableGrounds.contains(ground)) {
                    throw new IllegalArgumentException(
                        "Cell (" + x + ", " + y + ") of layer '" + groundLayerName
                            + "': '" + ground + "' is not a ground tile (layer == 0).");
                }
                tiles[x][y] = new Tile(ground);
            }
        }

        return new GameMap(tiles);
    }

    private void validatePrototypeRequirements(
        PluggableFactory factory,
        Set<String> availableGrounds,
        Set<String> availableInfras
    ) {
        for (PlaceableElement element : factory.getPrototypes()) {
            String requiredGround = element.getRequiredGround();
            if (!availableGrounds.contains(requiredGround)) {
                throw new IllegalArgumentException(
                    "Element '" + element.getId() + "' requires an unknown ground: " + requiredGround);
            }
            String requiredInfra = element.getRequiredInfra();
            if (!"EMPTY".equals(requiredInfra) && !availableInfras.contains(requiredInfra)) {
                throw new IllegalArgumentException(
                    "Element '" + element.getId()
                        + "' requires an unknown infrastructure: " + requiredInfra);
            }
        }
    }

    private String requireMapString(MapProperties props, String name) {
        Object raw = props.get(name);
        if (raw == null || raw.toString().isBlank()) {
            throw new IllegalArgumentException(
                "Missing or empty map property: '" + name + "' (Map > Map Properties in Tiled).");
        }
        return raw.toString().trim();
    }

    private int readInt(MapProperties props, String name, String context) {
        Object raw = props.get(name);
        if (raw == null) {
            throw new IllegalArgumentException(
                "Missing property '" + name + "' on " + context + ": integer expected.");
        }
        if (raw instanceof Integer i) {
            return i;
        }
        try {
            return Integer.parseInt(raw.toString().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Property '" + name + "' on " + context + ": integer expected (got '" + raw + "').",
                e);
        }
    }

    private float readFloat(MapProperties props, String name, String context) {
        Object raw = props.get(name);
        if (raw == null) {
            throw new IllegalArgumentException(
                "Missing property '" + name + "' on " + context + ": decimal number expected.");
        }
        if (raw instanceof Number n) {
            return n.floatValue();
        }
        try {
            return Float.parseFloat(raw.toString().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Property '" + name + "' on " + context + ": decimal number expected (got '" + raw + "').",
                e);
        }
    }

    private String resolveId(MapProperties props) {
        Object raw = props.get("id");
        if (raw == null) {
            return null;
        }
        String id = raw.toString().trim();
        return id.isEmpty() ? null : id;
    }

    private String requireNonBlank(String value, String elementId, String propertyName, int tileId) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                "Missing required property '" + propertyName + "' on tile " + tileId
                    + " ('" + elementId + "').");
        }
        return value.trim();
    }
}

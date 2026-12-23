package com.urbanis.loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapGroupLayer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TiledMapTileSet;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.SerializationException;
import com.badlogic.gdx.utils.XmlReader;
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
 * <p>
 * Every mistake in the map is reported with an {@link IllegalArgumentException} whose message
 * says what to fix and where, using the tile numbers shown by Tiled.
 */
public final class TiledMapLoader {

    private final TmxMapLoader tmxMapLoader;
    private final TmxMapLoader.Parameters parameters;

    /**
     * Creates a loader whose textures keep sharp pixels when the map is zoomed,
     * as the tiles are pixel art.
     */
    public TiledMapLoader() {
        this.tmxMapLoader = new TmxMapLoader();
        this.parameters = new TmxMapLoader.Parameters();
        this.parameters.textureMinFilter = TextureFilter.Nearest;
        this.parameters.textureMagFilter = TextureFilter.Nearest;
        this.parameters.generateMipMaps = false;
    }

    /**
     * Loads a Tiled map and turns it into the objects of the game.
     * <p>
     * The ground layer is required and every one of its cells must hold a ground. The
     * infrastructure and construction layers are optional, but a tile layer with any other name
     * is refused, as well as a group of layers. The elements painted in them are placed for free when the game starts, and must
     * follow the same placement rules as a construction made by the player.
     * <p>
     * If loading fails, the map is released before the exception is thrown.
     *
     * @param filePath                path of the {@code .tmx} map, relative to the {@code assets} folder
     *                                (for example {@code "maps/first_map.tmx"})
     * @param groundLayerName         name of the tile layer holding the grounds (layer 0)
     * @param infrastructureLayerName name of the optional tile layer holding the elements of layer 1
     * @param constructionLayerName   name of the optional tile layer holding the elements of layer 2
     * @return the map, the factory, the settings and the textures read from Tiled
     * @throws NullPointerException     if a layer name is {@code null}
     * @throws IllegalArgumentException if the map is missing or invalid; the message says what to fix
     * @throws IllegalStateException    if the map file exists but cannot be read by LibGDX
     */
    public MapLoadResult load(
        String filePath,
        String groundLayerName,
        String infrastructureLayerName,
        String constructionLayerName
    ) {
        Objects.requireNonNull(groundLayerName, "groundLayerName must not be null");
        Objects.requireNonNull(infrastructureLayerName, "infrastructureLayerName must not be null");
        Objects.requireNonNull(constructionLayerName, "constructionLayerName must not be null");
        TiledMap tiledMap = loadRawMap(filePath);
        try {
            checkOrientation(tiledMap);
            checkLayers(tiledMap, List.of(groundLayerName, infrastructureLayerName, constructionLayerName));
            GameSettings settings = parseGameSettings(tiledMap.getProperties());
            PluggableFactory factory = new PluggableFactory();
            Map<String, TextureRegion> textures = new HashMap<>();
            Set<String> availableGrounds = new HashSet<>();

            parseTilesets(tiledMap, factory, textures, availableGrounds);

            TiledMapTileLayer groundLayer = resolveTileLayer(tiledMap, groundLayerName);
            GameMap gameMap = buildGameMap(groundLayer, groundLayerName, availableGrounds);
            validatePrototypeRequirements(factory, availableGrounds);

            // Layer 1 first, because the elements of layer 2 may need an infrastructure below them.
            populateLayer(tiledMap, gameMap, factory, infrastructureLayerName, 1);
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

    private TiledMap loadRawMap(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Map file path cannot be null or blank.");
        }
        FileHandle file = Gdx.files.internal(filePath);
        if (!file.exists()) {
            throw new IllegalArgumentException("Map file not found in assets/: " + filePath);
        }
        try {
            checkNotInfinite(file);
            return tmxMapLoader.load(filePath, parameters);
        } catch (GdxRuntimeException | SerializationException e) {
            throw new IllegalStateException("Failed to load Tiled map: " + filePath + " (" + e.getMessage() + ")", e);
        } catch (NumberFormatException e) {
            // LibGDX converts the properties typed int or float in Tiled itself, before this loader reads them.
            throw new IllegalArgumentException("Failed to load Tiled map: " + filePath
                + ": a property declared as int or float in Tiled holds a value that is not a number ("
                + e.getMessage() + ").", e);
        }
    }

    /**
     * Refuses an infinite map before LibGDX loads it, because LibGDX crashes on it without
     * saying why.
     */
    private void checkNotInfinite(FileHandle file) {
        if ("1".equals(new XmlReader().parse(file).getAttribute("infinite", "0"))) {
            throw new IllegalArgumentException(
                "The map must not be infinite: uncheck Map > Map Properties > Infinite in Tiled.");
        }
    }

    private void checkOrientation(TiledMap tiledMap) {
        Object orientation = tiledMap.getProperties().get("orientation");
        if (!"isometric".equals(orientation)) {
            throw new IllegalArgumentException(
                "The map must be isometric, but its orientation is '" + orientation
                    + "' (Map > Map Properties > Orientation in Tiled).");
        }
    }

    /**
     * Checks that every tile layer has a name known by the game, used only once, and is not inside
     * a group. Otherwise, the elements of the layer would disappear without a message.
     */
    private void checkLayers(TiledMap tiledMap, List<String> knownNames) {
        for (MapGroupLayer group : tiledMap.getLayers().getByType(MapGroupLayer.class)) {
            throw new IllegalArgumentException(
                "The game does not read groups of layers: move the layers out of the group '" + group.getName() + "'.");
        }
        Set<String> usedNames = new HashSet<>();
        for (TiledMapTileLayer layer : tiledMap.getLayers().getByType(TiledMapTileLayer.class)) {
            if (!knownNames.contains(layer.getName())) {
                throw new IllegalArgumentException(
                    "Unknown tile layer '" + layer.getName() + "': the tile layers must be named "
                        + String.join(", ", knownNames) + " (lower and upper case matter).");
            }
            if (!usedNames.add(layer.getName())) {
                throw new IllegalArgumentException(
                    "Several tile layers have the same name '" + layer.getName() + "': keep only one.");
            }
        }
    }

    private GameSettings parseGameSettings(MapProperties mapProps) {
        String context = "the map (Map > Map Properties in Tiled)";
        return new GameSettings(
            readString(mapProps, "mapName", context),
            readInt(mapProps, "startingBalance", context),
            readFloat(mapProps, "incomeInterval", context),
            readInt(mapProps, "goalBalance", context)
        );
    }

    private void parseTilesets(
        TiledMap tiledMap,
        PluggableFactory factory,
        Map<String, TextureRegion> textures,
        Set<String> availableGrounds
    ) {
        for (TiledMapTileSet tileSet : tiledMap.getTileSets()) {
            // LibGDX numbers the tiles of all tilesets together, starting at "firstgid";
            // subtracting it gives back the tile ID shown by Tiled.
            int firstGid = tileSet.getProperties().get("firstgid", 1, Integer.class);
            List<TiledMapTile> sortedTiles = new ArrayList<>();
            for (TiledMapTile tile : tileSet) {
                sortedTiles.add(tile);
            }
            // The tiles are stored unordered: sorting keeps the build menu in the order of the tileset.
            sortedTiles.sort(Comparator.comparingInt(TiledMapTile::getId));

            for (TiledMapTile tile : sortedTiles) {
                String context = "tile " + (tile.getId() - firstGid) + " of tileset '" + tileSet.getName() + "'";
                parseTile(tile, context, factory, textures, availableGrounds);
            }
        }
    }

    private void parseTile(
        TiledMapTile tile,
        String tileContext,
        PluggableFactory factory,
        Map<String, TextureRegion> textures,
        Set<String> availableGrounds
    ) {
        MapProperties props = tile.getProperties();
        String id = resolveId(props);
        boolean hasLayer = props.containsKey("layer");

        // A tile with neither property is not part of the game (a decoration, for example).
        if (id == null && !hasLayer) {
            return;
        }
        if (id == null) {
            throw new IllegalArgumentException(
                "The " + tileContext + " defines the 'layer' property but is missing 'id'.");
        }
        String context = tileContext + " ('" + id + "')";
        if (!hasLayer) {
            throw new IllegalArgumentException("Missing property 'layer' on " + context + ".");
        }
        if ("EMPTY".equals(id)) {
            throw new IllegalArgumentException(
                "The " + context + " uses a reserved id: EMPTY means that layer 1 is empty.");
        }
        // Grounds and elements share the texture map, so an id must be unique across all of them.
        if (textures.containsKey(id)) {
            throw new IllegalArgumentException(
                "The " + context + " uses an id that another tile already uses: each id must be unique.");
        }
        if (tile.getTextureRegion() == null) {
            throw new IllegalArgumentException("The " + context + " has no image.");
        }
        textures.put(id, tile.getTextureRegion());

        int layer = readInt(props, "layer", context);
        if (layer == 0) {
            availableGrounds.add(id);
            return;
        }
        factory.addPrototype(createPrototype(id, layer, props, context));
    }

    private PlaceableElement createPrototype(String id, int layer, MapProperties props, String context) {
        if (layer != 1 && layer != 2) {
            throw new IllegalArgumentException(
                "Property 'layer' on " + context + ": expected 0 (ground), 1 (infrastructure) "
                    + "or 2 (construction), got " + layer + ".");
        }
        int price = readInt(props, "price", context);
        String requiredGround = readString(props, "requiredGround", context);

        if (layer == 1) {
            return createInfrastructure(id, price, requiredGround, props, context);
        }

        String requiredInfra = readString(props, "requiredInfra", context);
        int income = props.containsKey("income") ? readInt(props, "income", context) : 0;
        if (income == 0) {
            return new NonIncomeElement(id, price, requiredGround, requiredInfra);
        }
        return new IncomeElement(id, price, requiredGround, requiredInfra, income);
    }

    /**
     * Creates an infrastructure, after checking that the tile does not set an income or a
     * required infrastructure that the game would silently ignore.
     */
    private Infrastructure createInfrastructure(
        String id,
        int price,
        String requiredGround,
        MapProperties props,
        String context
    ) {
        Infrastructure infrastructure = new Infrastructure(id, price, requiredGround);
        // The values are read from the infrastructure, so that its rules stay written in the model only.
        if (props.containsKey("income") && readInt(props, "income", context) != infrastructure.getIncome()) {
            throw new IllegalArgumentException(
                "Property 'income' on " + context + ": an infrastructure (layer 1) never earns gold. "
                    + "Remove the property or set it to " + infrastructure.getIncome() + ".");
        }
        if (props.containsKey("requiredInfra")
            && !readString(props, "requiredInfra", context).equals(infrastructure.getRequiredInfra())) {
            throw new IllegalArgumentException(
                "Property 'requiredInfra' on " + context + ": an infrastructure (layer 1) is always "
                    + "built on an empty layer 1. Remove the property or set it to "
                    + infrastructure.getRequiredInfra() + ".");
        }
        return infrastructure;
    }

    private TiledMapTileLayer resolveTileLayer(TiledMap tiledMap, String layerName) {
        TiledMapTileLayer layer = findTileLayer(tiledMap, layerName);
        if (layer == null) {
            throw new IllegalArgumentException(
                "The map has no tile layer named '" + layerName + "' (the layer of the grounds).");
        }
        return layer;
    }

    /**
     * Returns the tile layer with the given name, or {@code null} if the map has none.
     */
    private TiledMapTileLayer findTileLayer(TiledMap tiledMap, String layerName) {
        for (TiledMapTileLayer layer : tiledMap.getLayers().getByType(TiledMapTileLayer.class)) {
            if (layerName.equals(layer.getName())) {
                return layer;
            }
        }
        return null;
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
                String context = "cell (" + x + ", " + y + ") of layer '" + groundLayerName + "'";
                // LibGDX counts rows from the bottom, while the model and Tiled count them from the top.
                TiledMapTileLayer.Cell cell = layer.getCell(x, height - 1 - y);
                if (cell == null || cell.getTile() == null) {
                    throw new IllegalArgumentException("The " + context + " is empty: every cell needs a ground.");
                }
                String ground = resolveId(cell.getTile().getProperties());
                if (ground == null) {
                    throw new IllegalArgumentException(
                        "The " + context + " contains a tile without an 'id' property.");
                }
                if (!availableGrounds.contains(ground)) {
                    throw new IllegalArgumentException(
                        "The " + context + " contains '" + ground + "', which is not a ground (its 'layer' is not 0).");
                }
                tiles[x][y] = new Tile(ground);
            }
        }

        return new GameMap(tiles);
    }

    private void validatePrototypeRequirements(
        PluggableFactory factory,
        Set<String> availableGrounds
    ) {
        for (PlaceableElement element : factory.getPrototypes()) {
            String requiredGround = element.getRequiredGround();
            if (!availableGrounds.contains(requiredGround)) {
                throw new IllegalArgumentException(
                    "Element '" + element.getId() + "' requires an unknown ground: " + requiredGround);
            }
            String requiredInfra = element.getRequiredInfra();
            if (!"EMPTY".equals(requiredInfra)) {
                checkInfrastructure(element, findInfrastructure(factory, requiredInfra));
            }
        }
    }

    /**
     * Checks that the infrastructure required by an element exists and is built on the same ground.
     * Otherwise, the player would see the element in the menu but could never build it.
     */
    private void checkInfrastructure(PlaceableElement element, PlaceableElement infrastructure) {
        if (infrastructure == null) {
            throw new IllegalArgumentException(
                "Element '" + element.getId()
                    + "' requires an unknown infrastructure: " + element.getRequiredInfra());
        }
        if (!infrastructure.getRequiredGround().equals(element.getRequiredGround())) {
            throw new IllegalArgumentException(
                "Element '" + element.getId() + "' can never be built: it requires the ground "
                    + element.getRequiredGround() + ", but " + infrastructure.getId()
                    + " is built on " + infrastructure.getRequiredGround() + ".");
        }
    }

    /**
     * Returns the element of layer 1 with the given identifier, or {@code null} if there is none.
     */
    private PlaceableElement findInfrastructure(PluggableFactory factory, String id) {
        for (PlaceableElement element : factory.getPrototypes()) {
            if (element.getTargetLayer() == 1 && element.getId().equals(id)) {
                return element;
            }
        }
        return null;
    }

    /**
     * Places the elements painted in an optional tile layer of Tiled on the given layer of the map.
     * Does nothing if the map has no layer with this name.
     */
    private void populateLayer(
        TiledMap tiledMap,
        GameMap gameMap,
        PluggableFactory factory,
        String layerName,
        int expectedLayer
    ) {
        TiledMapTileLayer tiledLayer = findTileLayer(tiledMap, layerName);
        if (tiledLayer == null) {
            return;
        }

        int height = gameMap.getHeight();
        for (int x = 0; x < gameMap.getWidth(); x++) {
            for (int y = 0; y < height; y++) {
                TiledMapTileLayer.Cell cell = tiledLayer.getCell(x, height - 1 - y);
                if (cell == null || cell.getTile() == null) {
                    continue;
                }
                String context = "cell (" + x + ", " + y + ") of layer '" + layerName + "'";
                MapProperties props = cell.getTile().getProperties();
                String id = resolveId(props);
                if (id == null) {
                    throw new IllegalArgumentException(
                        "The " + context + " contains a tile without an 'id' property.");
                }

                int tileLayer = readInt(props, "layer", context);
                if (tileLayer != expectedLayer) {
                    throw new IllegalArgumentException(
                        "The " + context + " contains '" + id + "', which belongs to layer " + tileLayer
                            + " (expected layer " + expectedLayer + ").");
                }

                // The tile checks the placement rules itself and changes nothing if they are not met.
                if (!gameMap.getTile(x, y).place(factory.build(id))) {
                    throw new IllegalArgumentException(
                        "Cannot place '" + id + "' on the " + context + " "
                            + "(wrong ground, wrong infrastructure below it, or layer 2 already used).");
                }
            }
        }
    }

    /**
     * Returns the {@code id} property of a tile, or {@code null} if it is missing or blank.
     */
    private String resolveId(MapProperties props) {
        Object raw = props.get("id");
        if (raw == null || raw.toString().isBlank()) {
            return null;
        }
        return raw.toString().trim();
    }

    /**
     * Reads a required property as text. Every property is read this way, whatever its type in
     * Tiled, so that a property of the wrong type gives a clear message instead of a crash.
     */
    private String readString(MapProperties props, String name, String context) {
        Object raw = props.get(name);
        if (raw == null || raw.toString().isBlank()) {
            throw new IllegalArgumentException("Missing property '" + name + "' on " + context + ".");
        }
        return raw.toString().trim();
    }

    private int readInt(MapProperties props, String name, String context) {
        String text = readString(props, name, context);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Property '" + name + "' on " + context + ": an integer is expected, got '" + text + "'.", e);
        }
    }

    private float readFloat(MapProperties props, String name, String context) {
        String text = readString(props, name, context);
        try {
            return Float.parseFloat(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Property '" + name + "' on " + context + ": a decimal number is expected, got '" + text + "'.", e);
        }
    }
}

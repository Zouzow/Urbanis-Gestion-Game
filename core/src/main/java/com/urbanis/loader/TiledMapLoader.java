package com.urbanis.loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapGroupLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TiledMapTileSet;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.utils.Array;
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
     * infrastructure and construction layers are optional. The elements painted in them are placed
     * for free when the game starts, and must follow the same placement rules as a construction
     * made by the player. A tile layer with any other name is refused, as well as a group of layers.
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
            GameSettings settings = parseGameSettings(tiledMap);
            PluggableFactory factory = new PluggableFactory();
            Map<String, TextureRegion> textures = new HashMap<>();
            Set<String> availableGrounds = new HashSet<>();

            parseTilesets(tiledMap, factory, textures, availableGrounds);

            TiledMapTileLayer groundLayer = findTileLayer(tiledMap, groundLayerName);
            if (groundLayer == null) {
                throw new IllegalArgumentException(
                    "The map has no tile layer named '" + groundLayerName + "' (the layer of the grounds).");
            }
            GameMap gameMap = buildGameMap(groundLayer, availableGrounds);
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
        Array<MapGroupLayer> groups = tiledMap.getLayers().getByType(MapGroupLayer.class);
        if (groups.notEmpty()) {
            throw new IllegalArgumentException("The game does not read groups of layers: "
                + "move the layers out of the group '" + groups.first().getName() + "'.");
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

    private GameSettings parseGameSettings(TiledMap tiledMap) {
        TiledProperties map =
            new TiledProperties(tiledMap.getProperties(), "the map (Map > Map Properties in Tiled)");
        return new GameSettings(
            map.readString("mapName"),
            map.readInt("startingBalance"),
            map.readFloat("incomeInterval"),
            map.readInt("goalBalance")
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
                String owner = "tile " + (tile.getId() - firstGid) + " of tileset '" + tileSet.getName() + "'";
                parseTile(tile, owner, factory, textures, availableGrounds);
            }
        }
    }

    private void parseTile(
        TiledMapTile tile,
        String owner,
        PluggableFactory factory,
        Map<String, TextureRegion> textures,
        Set<String> availableGrounds
    ) {
        TiledProperties tileProperties = new TiledProperties(tile.getProperties(), owner);
        String id = tileProperties.findString("id");
        // A tile with neither property is not part of the game (a decoration, for example).
        if (id == null && !tileProperties.contains("layer")) {
            return;
        }
        if (id == null) {
            throw new IllegalArgumentException(
                "The " + owner + " defines the 'layer' property but is missing 'id'.");
        }

        // From here on, error messages also give the id of the tile.
        TiledProperties properties = new TiledProperties(tile.getProperties(), owner + " ('" + id + "')");
        int layer = properties.readInt("layer");
        // The model refuses this id too, but only for elements and without knowing the tile.
        if ("EMPTY".equals(id)) {
            throw new IllegalArgumentException(
                "The " + properties.getOwner() + " uses a reserved id: EMPTY means that layer 1 is empty.");
        }
        // Grounds and elements share the texture map, so an id must be unique across all of them.
        if (textures.containsKey(id)) {
            throw new IllegalArgumentException("The " + properties.getOwner()
                + " uses an id that another tile already uses: each id must be unique.");
        }
        if (tile.getTextureRegion() == null) {
            throw new IllegalArgumentException("The " + properties.getOwner() + " has no image.");
        }
        textures.put(id, tile.getTextureRegion());

        if (layer == 0) {
            properties.checkNames(List.of("id", "layer"));
            availableGrounds.add(id);
        } else {
            factory.addPrototype(createPrototype(id, layer, properties));
        }
    }

    private PlaceableElement createPrototype(String id, int layer, TiledProperties properties) {
        if (layer != 1 && layer != 2) {
            throw new IllegalArgumentException(
                "Property 'layer' on " + properties.getOwner() + ": expected 0 (ground), 1 (infrastructure) "
                    + "or 2 (construction), got " + layer + ".");
        }
        properties.checkNames(List.of("id", "layer", "price", "requiredGround", "requiredInfra", "income"));
        int price = properties.readInt("price");
        String requiredGround = properties.readString("requiredGround");
        if (layer == 1) {
            return createInfrastructure(id, price, requiredGround, properties);
        }

        String requiredInfra = properties.readString("requiredInfra");
        int income = properties.contains("income") ? properties.readInt("income") : 0;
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
        TiledProperties properties
    ) {
        Infrastructure infrastructure = new Infrastructure(id, price, requiredGround);
        // The values are read from the infrastructure, so that its rules stay written in the model only.
        if (properties.contains("income") && properties.readInt("income") != infrastructure.getIncome()) {
            throw new IllegalArgumentException(
                "Property 'income' on " + properties.getOwner() + ": an infrastructure (layer 1) never earns gold. "
                    + "Remove the property or set it to " + infrastructure.getIncome() + ".");
        }
        if (properties.contains("requiredInfra")
            && !properties.readString("requiredInfra").equals(infrastructure.getRequiredInfra())) {
            throw new IllegalArgumentException(
                "Property 'requiredInfra' on " + properties.getOwner() + ": an infrastructure (layer 1) is always "
                    + "built on an empty layer 1. Remove the property or set it to "
                    + infrastructure.getRequiredInfra() + ".");
        }
        return infrastructure;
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

    /**
     * Reads the tile painted in a cell of a layer, and checks that it has an {@code id}.
     *
     * @param x the column of the cell
     * @param y the row of the cell, counted from the top as in Tiled and in the model
     * @return the properties of the tile, or {@code null} if the cell is empty
     */
    private TiledProperties readCell(TiledMapTileLayer layer, int x, int y) {
        // LibGDX counts rows from the bottom.
        TiledMapTileLayer.Cell cell = layer.getCell(x, layer.getHeight() - 1 - y);
        if (cell == null || cell.getTile() == null) {
            return null;
        }
        TiledProperties tile = new TiledProperties(cell.getTile().getProperties(), describeCell(layer, x, y));
        if (tile.findString("id") == null) {
            throw new IllegalArgumentException(
                "The " + tile.getOwner() + " contains a tile without an 'id' property.");
        }
        return tile;
    }

    private String describeCell(TiledMapTileLayer layer, int x, int y) {
        return "cell (" + x + ", " + y + ") of layer '" + layer.getName() + "'";
    }

    private GameMap buildGameMap(TiledMapTileLayer layer, Set<String> availableGrounds) {
        Tile[][] tiles = new Tile[layer.getWidth()][layer.getHeight()];
        for (int x = 0; x < layer.getWidth(); x++) {
            for (int y = 0; y < layer.getHeight(); y++) {
                TiledProperties tile = readCell(layer, x, y);
                if (tile == null) {
                    throw new IllegalArgumentException(
                        "The " + describeCell(layer, x, y) + " is empty: every cell needs a ground.");
                }
                String ground = tile.readString("id");
                if (!availableGrounds.contains(ground)) {
                    throw new IllegalArgumentException("The " + tile.getOwner() + " contains '" + ground
                        + "', which is not a ground (its 'layer' is not 0).");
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
            if (element.requiresInfrastructure()) {
                checkInfrastructure(element, findInfrastructure(factory, element.getRequiredInfra()));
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

        for (int x = 0; x < gameMap.getWidth(); x++) {
            for (int y = 0; y < gameMap.getHeight(); y++) {
                TiledProperties tile = readCell(tiledLayer, x, y);
                if (tile != null) {
                    placeStartingElement(gameMap.getTile(x, y), tile, factory, expectedLayer);
                }
            }
        }
    }

    private void placeStartingElement(
        Tile target,
        TiledProperties tile,
        PluggableFactory factory,
        int expectedLayer
    ) {
        String id = tile.readString("id");
        int layer = tile.readInt("layer");
        if (layer != expectedLayer) {
            throw new IllegalArgumentException(
                "The " + tile.getOwner() + " contains '" + id + "', which belongs to layer " + layer
                    + " (expected layer " + expectedLayer + ").");
        }
        // The tile checks the placement rules itself and changes nothing if they are not met.
        if (!target.place(factory.build(id))) {
            throw new IllegalArgumentException(
                "Cannot place '" + id + "' on the " + tile.getOwner() + " "
                    + "(wrong ground, wrong infrastructure below it, or layer 2 already used).");
        }
    }
}

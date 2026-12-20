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
     * Charge uniquement le calque de sol (compatibilité avec les tests existants).
     */
    public MapLoadResult load(String filePath, String groundLayerName) {
        return load(filePath, groundLayerName, null, null);
    }

    /**
     * Charge une carte .tmx avec son sol et, s'ils sont présents, ses calques 1 et 2.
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

            // Ordre obligatoire : couche 1 avant couche 2 pour valider les prérequis (canPlace)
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
     * Remplit une couche optionnelle (1 ou 2) de la GameMap à partir d'un calque Tiled.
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
                        "Case (" + x + ", " + y + ") du calque '" + layerName
                            + "' : tuile sans propriété 'id'.");
                }

                int tileLayer = readInt(props, "layer", "la case (" + x + ", " + y + ") du calque '" + layerName + "'");
                if (tileLayer != expectedLayer) {
                    throw new IllegalArgumentException(
                        "Case (" + x + ", " + y + ") du calque '" + layerName
                            + "' : '" + id + "' appartient à la couche " + tileLayer
                            + " (attendu : couche " + expectedLayer + ").");
                }

                PlaceableElement element = factory.build(id);
                Tile tile = gameMap.getTile(x, y);
                if (!tile.canPlace(element)) {
                    throw new IllegalArgumentException(
                        "Case (" + x + ", " + y + ") du calque '" + layerName
                            + "' : impossible de placer '" + id + "' ici (prérequis non respectés).");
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
            readInt(mapProps, "startingBalance", "propriété de carte"),
            readFloat(mapProps, "incomeInterval", "propriété de carte"),
            readInt(mapProps, "goalBalance", "propriété de carte")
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
                    "La tuile " + tile.getId() + " possède la propriété 'layer' mais il manque 'id'.");
            }
            if (!hasLayer) {
                throw new IllegalArgumentException(
                    "La tuile " + tile.getId() + " ('" + id + "') doit définir la propriété 'layer'.");
            }

            int layer = readInt(props, "layer", "la tuile " + tile.getId() + " (" + id + ")");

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
        String context = "la tuile " + tileId + " (" + id + ")";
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
            "Couche cible invalide (" + layer + ") sur " + context + ".");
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
                        "La case (" + x + ", " + y + ") du calque '" + groundLayerName + "' est vide.");
                }
                String ground = resolveId(cell.getTile().getProperties());
                if (ground == null) {
                    throw new IllegalArgumentException(
                        "La case (" + x + ", " + y + ") du calque '" + groundLayerName
                            + "' contient une tuile sans propriété 'id'.");
                }
                if (!availableGrounds.contains(ground)) {
                    throw new IllegalArgumentException(
                        "Case (" + x + ", " + y + ") du calque '" + groundLayerName
                            + "' : " + ground + " n'est pas un sol (layer == 0).");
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
                    "L'élément '" + element.getId() + "' requiert un sol inconnu : " + requiredGround);
            }
            String requiredInfra = element.getRequiredInfra();
            if (!"EMPTY".equals(requiredInfra) && !availableInfras.contains(requiredInfra)) {
                throw new IllegalArgumentException(
                    "L'élément '" + element.getId()
                        + "' requiert une infrastructure inconnue : " + requiredInfra);
            }
        }
    }

    private String requireMapString(MapProperties props, String name) {
        Object raw = props.get(name);
        if (raw == null || raw.toString().isBlank()) {
            throw new IllegalArgumentException(
                "Propriété de carte manquante ou vide : '" + name + "' (Map > Map Properties dans Tiled).");
        }
        return raw.toString().trim();
    }

    private int readInt(MapProperties props, String name, String context) {
        Object raw = props.get(name);
        if (raw == null) {
            throw new IllegalArgumentException(
                "Propriété '" + name + "' manquante sur " + context + " : nombre entier attendu.");
        }
        if (raw instanceof Integer i) {
            return i;
        }
        try {
            return Integer.parseInt(raw.toString().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Propriété '" + name + "' de " + context + " : nombre entier attendu (reçu '" + raw + "').",
                e);
        }
    }

    private float readFloat(MapProperties props, String name, String context) {
        Object raw = props.get(name);
        if (raw == null) {
            throw new IllegalArgumentException(
                "Propriété '" + name + "' manquante sur " + context + " : nombre décimal attendu.");
        }
        if (raw instanceof Number n) {
            return n.floatValue();
        }
        try {
            return Float.parseFloat(raw.toString().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Propriété '" + name + "' de " + context + " : nombre décimal attendu (reçu '" + raw + "').",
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
                "Propriété requise '" + propertyName + "' manquante sur la tuile " + tileId
                    + " ('" + elementId + "').");
        }
        return value.trim();
    }
}

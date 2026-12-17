package com.urbanis.loader;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.urbanis.model.entity.PlaceableElement;
import com.urbanis.model.grid.GameMap;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable result returned after loading a Tiled (.tmx) map.
 *
 * @param gameMap    the initialized domain map grid
 * @param prototypes map of element IDs to prototype instances for the factory
 * @param textures   map of ground/element IDs to their loaded texture regions
 */
public record MapLoadResult(
    GameMap gameMap,
    Map<String, PlaceableElement> prototypes,
    Map<String, TextureRegion> textures
) {

    /**
     * Validates non-null components and wraps collections as unmodifiable copies.
     */
    public MapLoadResult {
        Objects.requireNonNull(gameMap, "GameMap cannot be null.");
        Objects.requireNonNull(prototypes, "Prototypes map cannot be null.");
        Objects.requireNonNull(textures, "Textures map cannot be null.");
        prototypes = Map.copyOf(prototypes);
        textures = Map.copyOf(textures);
    }
}

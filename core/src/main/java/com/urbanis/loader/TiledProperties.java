package com.urbanis.loader;

import com.badlogic.gdx.maps.MapProperties;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Reads the custom properties that Tiled stores on a map or on a tile.
 * <p>
 * It keeps the properties together with the name of their owner, so that every error message says
 * where the mistake is. Every property is read as text first, whatever its type in Tiled, so that
 * a property of the wrong type gives a clear message instead of a crash.
 */
final class TiledProperties {
    private final MapProperties properties;
    private final String owner;

    /**
     * Creates a reader for the given properties.
     *
     * @param properties the properties loaded by LibGDX
     * @param owner      what holds the properties, as shown in error messages (for example {@code "tile 6"})
     * @throws NullPointerException if an argument is {@code null}
     */
    TiledProperties(MapProperties properties, String owner) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.owner = Objects.requireNonNull(owner, "owner must not be null");
    }

    String getOwner() {
        return owner;
    }

    boolean contains(String name) {
        return properties.containsKey(name);
    }

    /**
     * Checks that there is no other property than the expected ones. Otherwise, a misspelled
     * optional property would be ignored without a message.
     *
     * @throws IllegalArgumentException if a property is not in {@code expectedNames}
     */
    void checkNames(List<String> expectedNames) {
        // LibGDX stores these built-in fields of a Tiled tile together with its custom properties.
        List<String> builtInNames = List.of("type", "probability", "terrain");
        Iterator<String> names = properties.getKeys();
        while (names.hasNext()) {
            String name = names.next();
            if (!expectedNames.contains(name) && !builtInNames.contains(name)) {
                throw new IllegalArgumentException("Unexpected property '" + name + "' on " + owner
                    + ": the game only reads " + String.join(", ", expectedNames)
                    + " here (lower and upper case matter).");
            }
        }
    }

    /**
     * Reads an optional property as text.
     *
     * @return the text without surrounding spaces, or {@code null} if the property is missing or blank
     */
    String findString(String name) {
        Object value = properties.get(name);
        if (value == null || value.toString().isBlank()) {
            return null;
        }
        return value.toString().trim();
    }

    /**
     * Reads a required property as text.
     *
     * @throws IllegalArgumentException if the property is missing or blank
     */
    String readString(String name) {
        String text = findString(name);
        if (text == null) {
            throw new IllegalArgumentException("Missing property '" + name + "' on " + owner + ".");
        }
        return text;
    }

    /**
     * Reads a required property as an integer.
     *
     * @throws IllegalArgumentException if the property is missing or is not an integer
     */
    int readInt(String name) {
        String text = readString(name);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Property '" + name + "' on " + owner + ": an integer is expected, got '" + text + "'.", e);
        }
    }

    /**
     * Reads a required property as a decimal number.
     *
     * @throws IllegalArgumentException if the property is missing or is not a number
     */
    float readFloat(String name) {
        String text = readString(name);
        try {
            return Float.parseFloat(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Property '" + name + "' on " + owner + ": a decimal number is expected, got '" + text + "'.", e);
        }
    }
}

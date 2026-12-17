package com.urbanis.model.factory;

import com.urbanis.model.entity.PlaceableElement;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Creates the placeable elements of the game by cloning registered prototypes.
 * <p>
 * This class implements the <b>Pluggable Factory</b> pattern, which combines
 * the Prototype and Abstract Factory patterns. The map loader registers one
 * prototype per element type described in Tiled, and the game then asks the
 * factory for new instances by identifier.
 * <p>
 * Instead of one attribute and one {@code buildPrototypeX()} method per type,
 * prototypes are stored in a map indexed by their identifier. A new element can
 * therefore be added from Tiled without modifying any Java code.
 */
public class PluggableFactory {
    /** Registered prototypes, kept in insertion order so that menus are predictable. */
    private final Map<String, PlaceableElement> prototypes = new LinkedHashMap<>();

    /**
     * Creates an empty factory. Prototypes are then added with {@link #addPrototype(PlaceableElement)}.
     */
    public PluggableFactory() {
    }

    /**
     * Registers a prototype under its identifier.
     *
     * @param prototype the element to use as a model for future instances
     * @throws NullPointerException     if {@code prototype} is {@code null}
     * @throws IllegalArgumentException if a prototype with the same identifier is already registered
     */
    public void addPrototype(PlaceableElement prototype) {
        Objects.requireNonNull(prototype, "prototype must not be null");
        String id = prototype.getId();
        if (prototypes.containsKey(id)) {
            throw new IllegalArgumentException("A prototype is already registered with id: " + id);
        }
        prototypes.put(id, prototype);
    }

    /**
     * Builds a new element by cloning the prototype registered under the given identifier.
     * Each call returns a distinct instance of the same concrete class as the prototype.
     *
     * @param id the identifier of the element to build
     * @return a new, independent copy of the prototype
     * @throws NullPointerException     if {@code id} is {@code null}
     * @throws IllegalArgumentException if no prototype is registered with {@code id}
     */
    public PlaceableElement build(String id) {
        return getPrototype(id).clone();
    }

    /**
     * Returns the prototype registered under the given identifier, for instance to read its price.
     * <p>
     * The returned object is the shared model, not an element to place on the map:
     * use {@link #build(String)} to obtain an instance for the game.
     *
     * @param id the identifier of the prototype
     * @return the registered prototype
     * @throws NullPointerException     if {@code id} is {@code null}
     * @throws IllegalArgumentException if no prototype is registered with {@code id}
     */
    public PlaceableElement getPrototype(String id) {
        Objects.requireNonNull(id, "id must not be null");
        PlaceableElement prototype = prototypes.get(id);
        if (prototype == null) {
            throw new IllegalArgumentException("No prototype registered with id: " + id);
        }
        return prototype;
    }

    /**
     * Returns all registered prototypes, in the order in which they were added.
     * This is typically used to fill the construction menu.
     *
     * @return a read-only view of the registered prototypes
     */
    public Collection<PlaceableElement> getPrototypes() {
        return Collections.unmodifiableCollection(prototypes.values());
    }
}

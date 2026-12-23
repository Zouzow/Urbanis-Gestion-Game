package com.urbanis.model.entity;

/**
 * Represents a layer 1 infrastructure element in Urbanis (e.g., concrete or bridge).
 * <p>
 * Infrastructures are placed directly on bare ground ({@code "EMPTY"}) and serve
 * as foundations for layer 2 elements. They generate no income by default.
 */
public class Infrastructure extends PlaceableElement {

    /**
     * Creates a new infrastructure prototype for layer 1.
     *
     * @param id             unique identifier (e.g., {@code "CONCRETE"}, {@code "BRIDGE"})
     * @param price          purchase cost in golds (greater than or equal to 0)
     * @param requiredGround required terrain on layer 0 ({@code "LAND"} or {@code "WATER"})
     * @throws NullPointerException     if {@code id} or {@code requiredGround} is {@code null}
     * @throws IllegalArgumentException if {@code id} is {@code "EMPTY"} or {@code price} is negative
     */
    public Infrastructure(String id, int price, String requiredGround) {
        super(id, price, 1, requiredGround, "EMPTY");
    }
}

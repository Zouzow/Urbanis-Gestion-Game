package com.urbanis.model.entity;

/**
 * Represents a layer 2 element that generates no income
 * (e.g., road, field, statue).
 */
public class NonIncomeElement extends PlaceableElement {

    /**
     * Creates a new non-income element prototype for layer 2.
     *
     * @param id             unique identifier (e.g., {@code "ROAD"}, {@code "FIELD"})
     * @param price          purchase cost in golds (greater than or equal to 0)
     * @param requiredGround required terrain on layer 0 ({@code "LAND"} or {@code "WATER"})
     * @param requiredInfra  required infrastructure on layer 1 ({@code "EMPTY"}, {@code "CONCRETE"}, or {@code "BRIDGE"})
     * @throws NullPointerException     if {@code id}, {@code requiredGround}, or {@code requiredInfra} is {@code null}
     * @throws IllegalArgumentException if {@code id} is {@code "EMPTY"} or {@code price} is negative
     */
    public NonIncomeElement(String id, int price, String requiredGround,
                            String requiredInfra) {
        super(id, price, 2, requiredGround, requiredInfra);
    }
}

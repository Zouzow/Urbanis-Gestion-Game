package com.urbanis.model.entity;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link PlaceableElement} and its subclasses: placement rules
 * from the construction table of the game, and validation of constructor arguments.
 */
class PlaceableElementTest {
    private final Infrastructure concrete = new Infrastructure("CONCRETE", 10, "LAND");
    private final Infrastructure bridge = new Infrastructure("BRIDGE", 20, "WATER");
    private final NonIncomeElement field = new NonIncomeElement("FIELD", 5, "LAND", "EMPTY");
    private final NonIncomeElement landRoad = new NonIncomeElement("ROAD_LAND", 5, "LAND", "CONCRETE");
    private final IncomeElement port = new IncomeElement("PORT", 50, "WATER", "BRIDGE", 8);

    @Test
    void infrastructureCanBePlacedOnItsGroundWhenLayerOneIsEmpty() {
        Assertions.assertTrue(concrete.canBePlacedOn("LAND", "EMPTY"));
        Assertions.assertTrue(bridge.canBePlacedOn("WATER", "EMPTY"));
    }

    @Test
    void infrastructureCannotBePlacedOnAnotherGround() {
        Assertions.assertFalse(concrete.canBePlacedOn("WATER", "EMPTY"));
        Assertions.assertFalse(bridge.canBePlacedOn("LAND", "EMPTY"));
    }

    @Test
    void infrastructureCannotBePlacedOnAnotherInfrastructure() {
        Assertions.assertFalse(concrete.canBePlacedOn("LAND", "CONCRETE"));
    }

    @Test
    void layerTwoElementCanBePlacedOnItsRequiredInfrastructure() {
        Assertions.assertTrue(landRoad.canBePlacedOn("LAND", "CONCRETE"));
        Assertions.assertTrue(port.canBePlacedOn("WATER", "BRIDGE"));
    }

    @Test
    void layerTwoElementCanRequireAnEmptyLayerOne() {
        Assertions.assertTrue(field.canBePlacedOn("LAND", "EMPTY"));
        Assertions.assertFalse(field.canBePlacedOn("LAND", "CONCRETE"));
    }

    @Test
    void layerTwoElementCannotBePlacedWithoutItsRequiredInfrastructure() {
        Assertions.assertFalse(landRoad.canBePlacedOn("LAND", "EMPTY"));
        Assertions.assertFalse(port.canBePlacedOn("WATER", "EMPTY"));
    }

    @Test
    void layerTwoElementCannotBePlacedOnTheRightInfrastructureButTheWrongGround() {
        Assertions.assertFalse(landRoad.canBePlacedOn("WATER", "CONCRETE"));
    }

    @Test
    void identifiersAreCaseSensitive() {
        Assertions.assertFalse(concrete.canBePlacedOn("land", "EMPTY"));
        Assertions.assertFalse(landRoad.canBePlacedOn("LAND", "concrete"));
    }

    @Test
    void cloneKeepsThePlacementRules() {
        PlaceableElement copy = landRoad.clone();

        Assertions.assertTrue(copy.canBePlacedOn("LAND", "CONCRETE"));
        Assertions.assertFalse(copy.canBePlacedOn("LAND", "EMPTY"));
    }

    @Test
    void canBePlacedOnRejectsANullGround() {
        Assertions.assertThrows(NullPointerException.class, () -> concrete.canBePlacedOn(null, "EMPTY"));
    }

    @Test
    void canBePlacedOnRejectsANullInfrastructure() {
        Assertions.assertThrows(NullPointerException.class, () -> concrete.canBePlacedOn("LAND", null));
    }

    @Test
    void constructorRejectsANegativePrice() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new Infrastructure("CONCRETE", -1, "LAND"));
        Assertions.assertThrows(IllegalArgumentException.class,
            () -> new NonIncomeElement("FIELD", -1, "LAND", "EMPTY"));
        Assertions.assertThrows(IllegalArgumentException.class,
            () -> new IncomeElement("FARM", -1, "LAND", "EMPTY", 5));
    }

    @Test
    void constructorAcceptsAFreeElement() {
        Assertions.assertEquals(0, new Infrastructure("CONCRETE", 0, "LAND").getPrice());
    }

    @Test
    void constructorRejectsATargetLayerLowerThanOne() {
        Assertions.assertThrows(IllegalArgumentException.class,
            () -> new PlaceableElement("GROUND_ITEM", 10, 0, "LAND", "EMPTY") { });
    }

    @Test
    void incomeElementRejectsANegativeIncome() {
        Assertions.assertThrows(IllegalArgumentException.class,
            () -> new IncomeElement("FARM", 30, "LAND", "EMPTY", -1));
    }

    @Test
    void incomeElementAcceptsAZeroIncome() {
        Assertions.assertEquals(0, new IncomeElement("FARM", 30, "LAND", "EMPTY", 0).getIncome());
    }

    @Test
    void onlyAnElementThatNeedsLayerOneRequiresAnInfrastructure() {
        Assertions.assertTrue(landRoad.requiresInfrastructure());
        Assertions.assertFalse(field.requiresInfrastructure());
        Assertions.assertFalse(concrete.requiresInfrastructure());
    }

    @Test
    void constructorRejectsTheReservedIdEmpty() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new Infrastructure("EMPTY", 10, "LAND"));
    }

    @Test
    void constructorRejectsANullId() {
        Assertions.assertThrows(NullPointerException.class, () -> new Infrastructure(null, 10, "LAND"));
    }
}

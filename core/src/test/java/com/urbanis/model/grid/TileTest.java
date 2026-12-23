package com.urbanis.model.grid;

import com.urbanis.model.entity.IncomeElement;
import com.urbanis.model.entity.Infrastructure;
import com.urbanis.model.entity.NonIncomeElement;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

class TileTest {

    @Test
    void constructorRejectsNullOrBlankGround() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new Tile(null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new Tile("  "));
    }

    @Test
    void canPlaceAndPlaceOnValidLayers() {
        Tile tile = new Tile("LAND");
        Infrastructure concrete = new Infrastructure("CONCRETE", 20, "LAND");
        IncomeElement house = new IncomeElement("HOUSE", 100, "LAND", "CONCRETE", 25);

        Assertions.assertTrue(tile.canPlace(concrete));
        Assertions.assertFalse(tile.canPlace(house));

        Assertions.assertTrue(tile.place(concrete));
        Assertions.assertEquals(concrete, tile.getElement(1));
        Assertions.assertTrue(tile.canPlace(house));

        Assertions.assertTrue(tile.place(house));
        Assertions.assertEquals(house, tile.getElement(2));
    }

    @Test
    void cannotPlaceOnTheWrongGroundOrInfrastructure() {
        Tile land = new Tile("LAND");
        Infrastructure bridge = new Infrastructure("BRIDGE", 35, "WATER");
        IncomeElement house = new IncomeElement("HOUSE", 100, "LAND", "CONCRETE", 25);

        Assertions.assertFalse(land.canPlace(bridge));
        land.place(new Infrastructure("ROAD_SLAB", 10, "LAND"));
        Assertions.assertFalse(land.canPlace(house));
    }

    @Test
    void cannotPlaceWhenLayer2AlreadyOccupied() {
        Tile tile = new Tile("LAND");
        Infrastructure concrete = new Infrastructure("CONCRETE", 20, "LAND");
        IncomeElement house = new IncomeElement("HOUSE", 100, "LAND", "CONCRETE", 25);
        NonIncomeElement road = new NonIncomeElement("ROAD", 10, "LAND", "CONCRETE");

        tile.place(concrete);
        tile.place(house);

        Assertions.assertFalse(tile.canPlace(road));
    }

    @Test
    void occupiedLayer2AlsoBlocksLayer1() {
        // A field is built on bare land: no concrete can be laid under it afterwards.
        Tile tile = new Tile("LAND");
        IncomeElement farm = new IncomeElement("FARM", 50, "LAND", "EMPTY", 10);
        Infrastructure concrete = new Infrastructure("CONCRETE", 20, "LAND");

        Assertions.assertTrue(tile.place(farm));

        Assertions.assertFalse(tile.canPlace(concrete));
    }

    @Test
    void refusedPlacementLeavesTheTileUnchanged() {
        Tile tile = new Tile("LAND");
        IncomeElement house = new IncomeElement("HOUSE", 100, "LAND", "CONCRETE", 25);

        Assertions.assertFalse(tile.place(house));

        Assertions.assertNull(tile.getElement(1));
        Assertions.assertNull(tile.getElement(2));
    }

    @Test
    void destroyTopLayerRemovesFromTopToBottomAndProtectsGround() {
        Tile tile = new Tile("LAND");
        Infrastructure concrete = new Infrastructure("CONCRETE", 20, "LAND");
        IncomeElement house = new IncomeElement("HOUSE", 100, "LAND", "CONCRETE", 25);

        tile.place(concrete);
        tile.place(house);

        Assertions.assertTrue(tile.destroyTopLayer());
        Assertions.assertNull(tile.getElement(2));
        Assertions.assertEquals(concrete, tile.getElement(1));

        Assertions.assertTrue(tile.destroyTopLayer());
        Assertions.assertNull(tile.getElement(1));

        Assertions.assertFalse(tile.destroyTopLayer());
        Assertions.assertEquals("LAND", tile.getGround());
    }

    @Test
    void getIncomeReturnsSumOfPlacedElements() {
        Tile tile = new Tile("LAND");
        Assertions.assertEquals(0, tile.getIncome());

        tile.place(new Infrastructure("CONCRETE", 20, "LAND"));
        Assertions.assertEquals(0, tile.getIncome());

        tile.place(new IncomeElement("HOUSE", 100, "LAND", "CONCRETE", 25));
        Assertions.assertEquals(25, tile.getIncome());
    }

    @Test
    void getElementHandlesEmptyAndInvalidLayers() {
        Tile tile = new Tile("LAND");
        Assertions.assertNull(tile.getElement(1));
        Assertions.assertNull(tile.getElement(2));

        Assertions.assertThrows(IllegalArgumentException.class, () -> tile.getElement(0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> tile.getElement(3));
    }

    @Test
    void getElementsGoesFromTheBottomToTheTop() {
        Tile tile = new Tile("LAND");
        Infrastructure concrete = new Infrastructure("CONCRETE", 20, "LAND");
        IncomeElement house = new IncomeElement("HOUSE", 100, "LAND", "CONCRETE", 25);
        Assertions.assertTrue(tile.getElements().isEmpty());

        tile.place(concrete);
        tile.place(house);

        Assertions.assertEquals(List.of(concrete, house), tile.getElements());
    }
}

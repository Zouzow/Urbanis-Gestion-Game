package com.urbanis.model.grid;

import com.urbanis.model.entity.IncomeElement;
import com.urbanis.model.entity.Infrastructure;
import com.urbanis.model.entity.NonIncomeElement;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TileTest {

    @Test
    public void canPlaceAndPlaceOnValidLayers() {
        Tile tile = new Tile("LAND");
        Infrastructure concrete = new Infrastructure("CONCRETE", 20, "LAND");
        IncomeElement house = new IncomeElement("HOUSE", 100, "LAND", "CONCRETE", 25);

        Assertions.assertTrue(tile.canPlace(concrete));
        Assertions.assertFalse(tile.canPlace(house));

        tile.place(concrete);
        Assertions.assertEquals(concrete, tile.getElement(1));
        Assertions.assertTrue(tile.canPlace(house));

        tile.place(house);
        Assertions.assertEquals(house, tile.getElement(2));
    }

    @Test
    public void cannotPlaceWhenLayer2AlreadyOccupied() {
        Tile tile = new Tile("LAND");
        Infrastructure concrete = new Infrastructure("CONCRETE", 20, "LAND");
        IncomeElement house = new IncomeElement("HOUSE", 100, "LAND", "CONCRETE", 25);
        NonIncomeElement road = new NonIncomeElement("ROAD", 10, "LAND", "CONCRETE");

        tile.place(concrete);
        tile.place(house);

        Assertions.assertFalse(tile.canPlace(road));
    }

    @Test
    public void destroyTopLayerRemovesFromTopToBottomAndProtectsGround() {
        Tile tile = new Tile("LAND");
        Infrastructure concrete = new Infrastructure("CONCRETE", 20, "LAND");
        IncomeElement house = new IncomeElement("HOUSE", 100, "LAND", "CONCRETE", 25);

        tile.place(concrete);
        tile.place(house);

        tile.destroyTopLayer();
        Assertions.assertNull(tile.getElement(2));
        Assertions.assertEquals(concrete, tile.getElement(1));

        tile.destroyTopLayer();
        Assertions.assertNull(tile.getElement(1));

        tile.destroyTopLayer();
        Assertions.assertEquals("LAND", tile.getGround());
    }

    @Test
    public void getIncomeReturnsSumOfPlacedElements() {
        Tile tile = new Tile("LAND");
        Assertions.assertEquals(0, tile.getIncome());

        tile.place(new Infrastructure("CONCRETE", 20, "LAND"));
        Assertions.assertEquals(0, tile.getIncome());

        tile.place(new IncomeElement("HOUSE", 100, "LAND", "CONCRETE", 25));
        Assertions.assertEquals(25, tile.getIncome());
    }

    @Test
    public void getElementHandlesEmptyAndInvalidLayers() {
        Tile tile = new Tile("LAND");
        Assertions.assertNull(tile.getElement(1));
        Assertions.assertNull(tile.getElement(2));

        Assertions.assertThrows(IllegalArgumentException.class, () -> tile.getElement(0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> tile.getElement(3));
    }
}

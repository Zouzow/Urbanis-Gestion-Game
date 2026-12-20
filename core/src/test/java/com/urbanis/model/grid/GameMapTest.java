package com.urbanis.model.grid;

import com.urbanis.model.entity.IncomeElement;
import com.urbanis.model.entity.Infrastructure;
import com.urbanis.model.entity.NonIncomeElement;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class GameMapTest {

    private GameMap createSampleMap() {
        Tile[][] grid = new Tile[3][2];
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 2; y++) {
                grid[x][y] = new Tile("LAND");
            }
        }
        return new GameMap(grid);
    }

    @Test
    public void isInsideChecksBoundaries() {
        GameMap map = createSampleMap();

        Assertions.assertTrue(map.isInside(0, 0));
        Assertions.assertTrue(map.isInside(2, 1));

        Assertions.assertFalse(map.isInside(-1, 0));
        Assertions.assertFalse(map.isInside(0, -1));
        Assertions.assertFalse(map.isInside(3, 0));
        Assertions.assertFalse(map.isInside(0, 2));
    }

    @Test
    public void getTotalIncomeSumsAllTiles() {
        GameMap map = createSampleMap();
        Assertions.assertEquals(0, map.getTotalIncome());

        Tile tile1 = map.getTile(0, 0);
        tile1.place(new Infrastructure("CONCRETE", 20, "LAND"));
        tile1.place(new IncomeElement("HOUSE", 100, "LAND", "CONCRETE", 30));

        Tile tile2 = map.getTile(1, 1);
        tile2.place(new Infrastructure("CONCRETE", 20, "LAND"));
        tile2.place(new NonIncomeElement("ROAD", 10, "LAND", "CONCRETE"));

        Tile tile3 = map.getTile(2, 1);
        tile3.place(new Infrastructure("CONCRETE", 20, "LAND"));
        tile3.place(new IncomeElement("MARKET", 200, "LAND", "CONCRETE", 45));

        Assertions.assertEquals(75, map.getTotalIncome());
    }
}

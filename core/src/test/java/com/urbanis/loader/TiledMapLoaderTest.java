package com.urbanis.loader;

import com.urbanis.HeadlessGdx;
import com.urbanis.model.grid.GameMap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/**
 * Unit tests for {@link TiledMapLoader}, on small maps written in a temporary folder.
 * Each invalid map is the valid one with a single mistake.
 */
class TiledMapLoaderTest {
    /** A 2x1 map of land, with concrete on the first cell and a house on it. */
    private final String validMap = """
        <?xml version="1.0" encoding="UTF-8"?>
        <map version="1.10" orientation="isometric" width="2" height="1" tilewidth="64" tileheight="32" infinite="0">
         <properties>
          <property name="mapName" value="Test"/>
          <property name="startingBalance" type="int" value="100"/>
          <property name="incomeInterval" type="float" value="2"/>
          <property name="goalBalance" type="int" value="0"/>
         </properties>
         <tileset firstgid="1" name="test" tilewidth="64" tileheight="48" tilecount="3" columns="0">
          <tile id="0">
           <properties>
            <property name="id" value="LAND"/>
            <property name="layer" type="int" value="0"/>
           </properties>
           <image source="tile.png" width="64" height="48"/>
          </tile>
          <tile id="1">
           <properties>
            <property name="id" value="CONCRETE"/>
            <property name="layer" type="int" value="1"/>
            <property name="price" type="int" value="20"/>
            <property name="requiredGround" value="LAND"/>
           </properties>
           <image source="tile.png" width="64" height="48"/>
          </tile>
          <tile id="2">
           <properties>
            <property name="id" value="HOUSE"/>
            <property name="layer" type="int" value="2"/>
            <property name="price" type="int" value="50"/>
            <property name="requiredGround" value="LAND"/>
            <property name="requiredInfra" value="CONCRETE"/>
            <property name="income" type="int" value="5"/>
           </properties>
           <image source="tile.png" width="64" height="48"/>
          </tile>
         </tileset>
         <layer id="1" name="ground" width="2" height="1"><data encoding="csv">1,1</data></layer>
         <layer id="2" name="infrastructure" width="2" height="1"><data encoding="csv">2,0</data></layer>
         <layer id="3" name="construction" width="2" height="1"><data encoding="csv">3,0</data></layer>
        </map>
        """;

    @TempDir
    private Path folder;

    @BeforeEach
    void setUp() throws IOException {
        new HeadlessGdx(1280, 720).install();
        ImageIO.write(new BufferedImage(64, 48, BufferedImage.TYPE_INT_ARGB), "png",
            folder.resolve("tile.png").toFile());
    }

    private MapLoadResult load(String map) throws IOException {
        Path file = folder.resolve("map.tmx");
        Files.writeString(file, map);
        return new TiledMapLoader().load(file.toString(), "ground", "infrastructure", "construction");
    }

    private void assertRefused(String map, String expectedInMessage) {
        IllegalArgumentException error =
            Assertions.assertThrows(IllegalArgumentException.class, () -> load(map));
        Assertions.assertTrue(error.getMessage().contains(expectedInMessage), error.getMessage());
    }

    @Test
    void aValidMapIsLoadedWithItsStartingElements() throws IOException {
        MapLoadResult result = load(validMap);

        GameMap map = result.getGameMap();
        Assertions.assertEquals("CONCRETE", map.getTile(0, 0).getElement(1).getId());
        Assertions.assertEquals("HOUSE", map.getTile(0, 0).getElement(2).getId());
        Assertions.assertEquals(5, map.getTotalIncome());
        Assertions.assertEquals(2, result.getFactory().getPrototypes().size());
        result.dispose();
    }

    @Test
    void theOptionalLayersCanBeMissing() throws IOException {
        String groundOnly = validMap.replaceAll("<layer id=\"[23]\".*</layer>", "");

        MapLoadResult result = load(groundOnly);

        Assertions.assertNull(result.getGameMap().getTile(0, 0).getElement(1));
        result.dispose();
    }

    @Test
    void aMisnamedTileLayerIsRefused() {
        assertRefused(validMap.replace("name=\"infrastructure\"", "name=\"Infrastructure\""), "'Infrastructure'");
        assertRefused(validMap.replace("name=\"construction\"", "name=\"constructions\""), "'constructions'");
    }

    @Test
    void theReservedIdEmptyIsRefused() {
        assertRefused(validMap.replace("value=\"HOUSE\"", "value=\"EMPTY\""), "reserved");
    }
}

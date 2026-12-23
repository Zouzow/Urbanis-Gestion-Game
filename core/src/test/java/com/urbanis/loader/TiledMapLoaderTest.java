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
import java.util.List;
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

    @Test
    void rowsAreCountedFromTheTopAsInTiled() throws IOException {
        String twoRows = validMap.replace("height=\"1\"", "height=\"2\"")
            .replace(">1,1<", ">1,1,1,1<").replace(">2,0<", ">2,0,0,0<").replace(">3,0<", ">3,0,0,0<");

        MapLoadResult result = load(twoRows);

        Assertions.assertNotNull(result.getGameMap().getTile(0, 0).getElement(2));
        Assertions.assertNull(result.getGameMap().getTile(0, 1).getElement(2));
        result.dispose();
    }

    // Maps that LibGDX cannot read

    @Test
    void anInfiniteMapIsRefused() {
        assertRefused(validMap.replace("infinite=\"0\"", "infinite=\"1\"")
            .replace(">1,1<", "><chunk x=\"0\" y=\"0\" width=\"16\" height=\"16\">1,1</chunk><"), "infinite");
    }

    @Test
    void anUnreadableFileIsReportedWithTheNameOfTheMap() {
        String missingTileset = validMap.replace("<layer id=\"1\"",
            "<tileset firstgid=\"50\" source=\"missing.tsx\"/><layer id=\"1\"");
        String truncated = validMap.substring(0, validMap.length() / 2);

        for (String map : List.of(missingTileset, truncated, validMap.replace("tile.png", "missing.png"))) {
            IllegalStateException error = Assertions.assertThrows(IllegalStateException.class, () -> load(map));
            Assertions.assertTrue(error.getMessage().contains("map.tmx"), error.getMessage());
        }
    }

    // Layers

    @Test
    void aGroupOfLayersIsRefused() {
        assertRefused(validMap.replace("<layer id=\"2\"", "<group id=\"9\" name=\"village\"><layer id=\"2\"")
            .replace("</map>", "</group></map>"), "'village'");
    }

    @Test
    void twoTileLayersWithTheSameNameAreRefused() {
        assertRefused(validMap.replace("name=\"construction\"", "name=\"infrastructure\""), "same name");
    }

    @Test
    void theGroundLayerIsRequiredAndMustBeFull() {
        assertRefused(validMap.replaceAll("<layer.*</layer>", ""), "no tile layer named 'ground'");
        assertRefused(validMap.replace(">1,1<", ">1,0<"), "cell (1, 0) of layer 'ground' is empty");
        assertRefused(validMap.replace(">1,1<", ">1,2<"), "'CONCRETE', which is not a ground");
    }

    @Test
    void startingElementsMustFollowTheRulesOfTheGame() {
        assertRefused(validMap.replace(">3,0<", ">0,3<"), "Cannot place 'HOUSE' on the cell (1, 0)");
        assertRefused(validMap.replace(">2,0<", ">3,0<"), "expected layer 1");
    }

    // Elements

    @Test
    void anElementThatCanNeverBeBuiltIsRefused() {
        // The house needs a bridge on land, but bridges are only built on water.
        String bridgeProperties = "<property name=\"price\" type=\"int\" value=\"1\"/>"
            + "<property name=\"requiredGround\" value=\"WATER\"/>";
        String map = validMap.replace("<property name=\"requiredInfra\" value=\"CONCRETE\"/>",
                "<property name=\"requiredInfra\" value=\"BRIDGE\"/>")
            .replace("<tile id=\"2\">", tile(3, "WATER", 0, "") + tile(4, "BRIDGE", 1, bridgeProperties) + "<tile id=\"2\">")
            .replace(">3,0<", ">0,0<");

        assertRefused(map, "'HOUSE' can never be built");
    }

    private String tile(int number, String id, int layer, String otherProperties) {
        return "<tile id=\"" + number + "\"><properties>"
            + "<property name=\"id\" value=\"" + id + "\"/>"
            + "<property name=\"layer\" type=\"int\" value=\"" + layer + "\"/>"
            + otherProperties
            + "</properties><image source=\"tile.png\" width=\"64\" height=\"48\"/></tile>";
    }

    @Test
    void aWrongPropertyIsReportedWithItsTile() {
        assertRefused(validMap.replace("name=\"price\" type=\"int\" value=\"50\"", "name=\"price\" value=\"cent\""),
            "Property 'price' on tile 2 of tileset 'test' ('HOUSE'): an integer is expected, got 'cent'");
        assertRefused(validMap.replace("<property name=\"price\" type=\"int\" value=\"50\"/>", ""),
            "Missing property 'price' on tile 2 of tileset 'test' ('HOUSE')");
        assertRefused(validMap.replace("<property name=\"id\" value=\"HOUSE\"/>", ""), "missing 'id'");
        assertRefused(validMap.replace("name=\"layer\" type=\"int\" value=\"2\"", "name=\"layer\" type=\"int\" value=\"5\""),
            "Property 'layer' on tile 2");
        assertRefused(validMap.replace("value=\"HOUSE\"", "value=\"CONCRETE\""), "each id must be unique");
    }

    @Test
    void aMisspelledPropertyIsRefused() {
        assertRefused(validMap.replace("name=\"income\"", "name=\"incomme\""),
            "Unexpected property 'incomme' on tile 2 of tileset 'test' ('HOUSE')");
    }

    @Test
    void aGroundCannotHaveThePropertiesOfAnElement() {
        assertRefused(validMap.replace("<property name=\"id\" value=\"LAND\"/>",
                "<property name=\"id\" value=\"LAND\"/><property name=\"price\" type=\"int\" value=\"10\"/>"),
            "Unexpected property 'price' on tile 0 of tileset 'test' ('LAND')");
    }

    @Test
    void theBuiltInFieldsOfATiledTileAreAccepted() throws IOException {
        MapLoadResult result = load(validMap.replace("<tile id=\"2\">",
            "<tile id=\"2\" type=\"Building\" probability=\"0.5\">"));

        Assertions.assertEquals(5, result.getFactory().getPrototype("HOUSE").getIncome());
        result.dispose();
    }

    @Test
    void anUnknownRequirementIsRefused() {
        assertRefused(validMap.replace("name=\"requiredGround\" value=\"LAND\"", "name=\"requiredGround\" value=\"Land\""),
            "unknown ground: Land");
        assertRefused(validMap.replace("name=\"requiredInfra\" value=\"CONCRETE\"", "name=\"requiredInfra\" value=\"HOUSE\""),
            "unknown infrastructure: HOUSE");
    }

    @Test
    void anInfrastructureCannotEarnGold() {
        assertRefused(validMap.replace("value=\"20\"/>", "value=\"20\"/><property name=\"income\" type=\"int\" value=\"3\"/>"),
            "never earns gold");
    }

    @Test
    void theSettingsOfTheGameAreRequired() {
        assertRefused(validMap.replace("<property name=\"mapName\" value=\"Test\"/>", ""), "Missing property 'mapName'");
        assertRefused(validMap.replace("orientation=\"isometric\"", "orientation=\"orthogonal\""), "must be isometric");
    }
}

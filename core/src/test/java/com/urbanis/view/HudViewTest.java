package com.urbanis.view;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.urbanis.HeadlessGdx;
import com.urbanis.model.GameModel;
import com.urbanis.model.GameSettings;
import com.urbanis.model.entity.Infrastructure;
import com.urbanis.model.entity.NonIncomeElement;
import com.urbanis.model.factory.PluggableFactory;
import com.urbanis.model.grid.GameMap;
import com.urbanis.model.grid.Tile;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

/**
 * Unit tests for {@link HudView} (runs without a LibGDX window).
 * <p>
 * The map is a single tile of land. The menu holds two buttons, side by side at the bottom left.
 */
class HudViewTest {
    private final TextureRegion icon = new TextureRegion();

    private GameModel model;
    private HudView hud;

    @BeforeEach
    void setUp() {
        new HeadlessGdx(1280, 720).install();
        PluggableFactory factory = new PluggableFactory();
        factory.addPrototype(new Infrastructure("CONCRETE", 20, "LAND"));
        factory.addPrototype(new NonIncomeElement("STATUE", 500, "LAND", "CONCRETE"));
        model = new GameModel(new GameMap(new Tile[][] {{new Tile("LAND")}}), factory,
            new GameSettings("Test", 100, 1f, 0));
        hud = new HudView(model, Map.of("CONCRETE", icon, "STATUE", icon));
    }

    @AfterEach
    void tearDown() {
        hud.dispose();
    }

    @Test
    void aMissingIconIsReportedWithTheElement() {
        IllegalStateException error = Assertions.assertThrows(IllegalStateException.class,
            () -> new HudView(model, Map.of("CONCRETE", icon)));

        Assertions.assertTrue(error.getMessage().contains("STATUE"));
    }

    // Clicks

    @Test
    void theButtonsFollowTheOrderOfThePrototypes() {
        Assertions.assertEquals("CONCRETE", hud.getPrototypeIdAt(60, 680));
        Assertions.assertEquals("STATUE", hud.getPrototypeIdAt(190, 680));
        Assertions.assertNull(hud.getPrototypeIdAt(640, 360));
    }

    @Test
    void theHudCoversTheTopBarAndTheButtonsOnly() {
        Assertions.assertTrue(hud.covers(640, 0));
        Assertions.assertTrue(hud.covers(640, 35));
        Assertions.assertFalse(hud.covers(640, 36));
        Assertions.assertTrue(hud.covers(60, 680));
        Assertions.assertFalse(hud.covers(640, 680));
    }

    @Test
    void theButtonsMoveToASecondRowInANarrowWindow() {
        hud.resize(200, 400);

        Assertions.assertEquals("CONCRETE", hud.getPrototypeIdAt(60, 360));
        Assertions.assertEquals("STATUE", hud.getPrototypeIdAt(60, 270));
    }

    // Refusal messages

    @Test
    void theMessageGivesTheReasonOfTheRefusal() {
        hud.showRefusalFor(5, 5, "CONCRETE");
        Assertions.assertEquals("Cannot build outside the map.", hud.getStatusMessage());

        hud.showRefusalFor(0, 0, "STATUE");
        Assertions.assertEquals("Not enough gold for STATUE.", hud.getStatusMessage());

        Assertions.assertTrue(model.construct(0, 0, "CONCRETE"));
        hud.showRefusalFor(0, 0, "CONCRETE");
        Assertions.assertEquals("Cannot place CONCRETE on this tile.", hud.getStatusMessage());
    }

    @Test
    void theMessageCanBeCleared() {
        hud.showRefusalFor(5, 5, "CONCRETE");

        hud.clearMessage();

        Assertions.assertNull(hud.getStatusMessage());
    }

    @Test
    void anUnknownElementIsRejectedEvenOutsideTheMap() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> hud.showRefusalFor(5, 5, "UNKNOWN"));
    }

    @Test
    void aMessageCanBeAnInformationOrAnError() {
        hud.showInfo("Game saved.");
        Assertions.assertEquals("Game saved.", hud.getStatusMessage());

        hud.showError("Cannot build outside the map.");
        Assertions.assertEquals("Cannot build outside the map.", hud.getStatusMessage());
    }
}

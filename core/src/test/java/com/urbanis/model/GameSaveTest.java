package com.urbanis.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link GameSave} and {@link SavedElement}.
 */
class GameSaveTest {
    @Test
    void constructorRejectsInvalidValues() {
        for (float time : new float[] {-1f, Float.NaN, Float.POSITIVE_INFINITY}) {
            Assertions.assertThrows(IllegalArgumentException.class, () -> new GameSave(0, time, List.of()));
        }
        Assertions.assertThrows(IllegalArgumentException.class, () -> new GameSave(-1, 0f, List.of()));
    }

    @Test
    void theElementsCannotBeModified() {
        List<SavedElement> elements = new ArrayList<>(List.of(new SavedElement(0, 0, "FIELD")));
        GameSave save = new GameSave(0, 0f, elements);

        elements.clear();

        Assertions.assertEquals(1, save.getElements().size());
        Assertions.assertThrows(UnsupportedOperationException.class, () -> save.getElements().clear());
    }

    @Test
    void aSavedElementNeedsAnId() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SavedElement(0, 0, null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SavedElement(0, 0, " "));
    }
}

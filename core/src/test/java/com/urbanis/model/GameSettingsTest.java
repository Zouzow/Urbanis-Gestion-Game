package com.urbanis.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link GameSettings}.
 */
class GameSettingsTest {

    @Test
    void keepsTheGivenValues() {
        GameSettings settings = new GameSettings("Island", 100, 2.5f, 1000);

        Assertions.assertEquals("Island", settings.mapName());
        Assertions.assertEquals(100, settings.startingBalance());
        Assertions.assertEquals(2.5f, settings.incomeInterval());
        Assertions.assertEquals(1000, settings.goalBalance());
    }

    @Test
    void acceptsZeroAsStartingBalanceAndGoal() {
        GameSettings settings = new GameSettings("Island", 0, 1f, 0);

        Assertions.assertEquals(0, settings.startingBalance());
        Assertions.assertEquals(0, settings.goalBalance());
    }

    @Test
    void acceptsAnEmptyMapName() {
        Assertions.assertEquals("", new GameSettings("", 100, 1f, 0).mapName());
    }

    @Test
    void acceptsAVeryShortIncomeInterval() {
        Assertions.assertEquals(0.01f, new GameSettings("Island", 100, 0.01f, 0).incomeInterval());
    }

    @Test
    void rejectsANullMapName() {
        Assertions.assertThrows(NullPointerException.class, () -> new GameSettings(null, 100, 1f, 0));
    }

    @Test
    void rejectsANegativeStartingBalance() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new GameSettings("Island", -1, 1f, 0));
    }

    @Test
    void rejectsAZeroIncomeInterval() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new GameSettings("Island", 100, 0f, 0));
    }

    @Test
    void rejectsANegativeIncomeInterval() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new GameSettings("Island", 100, -1f, 0));
    }

    @Test
    void rejectsAnIncomeIntervalThatIsNotANumber() {
        Assertions.assertThrows(IllegalArgumentException.class,
            () -> new GameSettings("Island", 100, Float.NaN, 0));
    }

    @Test
    void rejectsAnInfiniteIncomeInterval() {
        Assertions.assertThrows(IllegalArgumentException.class,
            () -> new GameSettings("Island", 100, Float.POSITIVE_INFINITY, 0));
    }

    @Test
    void rejectsANegativeGoalBalance() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new GameSettings("Island", 100, 1f, -1));
    }

    @Test
    void hasNoGoalWhenGoalBalanceIsZero() {
        Assertions.assertFalse(new GameSettings("Island", 100, 1f, 0).hasGoal());
    }

    @Test
    void hasAGoalWhenGoalBalanceIsPositive() {
        Assertions.assertTrue(new GameSettings("Island", 100, 1f, 1000).hasGoal());
    }

    @Test
    void settingsWithTheSameValuesAreEqual() {
        Assertions.assertEquals(new GameSettings("Island", 100, 1f, 0), new GameSettings("Island", 100, 1f, 0));
    }
}

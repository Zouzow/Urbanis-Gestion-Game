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

        Assertions.assertEquals("Island", settings.getMapName());
        Assertions.assertEquals(100, settings.getStartingBalance());
        Assertions.assertEquals(2.5f, settings.getIncomeInterval());
        Assertions.assertEquals(1000, settings.getGoalBalance());
    }

    @Test
    void acceptsZeroAsStartingBalanceAndGoal() {
        GameSettings settings = new GameSettings("Island", 0, 1f, 0);

        Assertions.assertEquals(0, settings.getStartingBalance());
        Assertions.assertEquals(0, settings.getGoalBalance());
    }

    @Test
    void acceptsAnEmptyMapName() {
        Assertions.assertEquals("", new GameSettings("", 100, 1f, 0).getMapName());
    }

    @Test
    void acceptsAVeryShortIncomeInterval() {
        Assertions.assertEquals(0.01f, new GameSettings("Island", 100, 0.01f, 0).getIncomeInterval());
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
}

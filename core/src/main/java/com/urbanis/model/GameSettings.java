package com.urbanis.model;

import java.util.Objects;

/**
 * Holds the settings of a game, as defined in the properties of the Tiled map.
 * <p>
 * The settings are created by the map loader and checked here, so that the rules
 * on valid values are written once, in the model. A {@code GameSettings} object
 * can therefore never hold an invalid value.
 *
 * @param mapName         the name of the map, shown to the player
 * @param startingBalance the golds the player has when the game starts (greater than or equal to 0)
 * @param incomeInterval  the time between two income payments, in seconds (strictly positive)
 * @param goalBalance     the golds to reach to win the game, or {@code 0} for a game without a goal
 */
public record GameSettings(String mapName, int startingBalance, float incomeInterval, int goalBalance) {

    /**
     * Checks the settings before creating them.
     *
     * @throws NullPointerException     if {@code mapName} is {@code null}
     * @throws IllegalArgumentException if {@code startingBalance} or {@code goalBalance} is negative,
     *                                  or if {@code incomeInterval} is not a strictly positive, finite number
     */
    public GameSettings {
        Objects.requireNonNull(mapName, "mapName must not be null");
        if (startingBalance < 0) {
            throw new IllegalArgumentException("startingBalance cannot be negative, got: " + startingBalance);
        }
        // Without a strictly positive interval, income would be paid endlessly in a single frame.
        // The negated comparison also rejects NaN, for which every comparison is false.
        if (!(incomeInterval > 0) || Float.isInfinite(incomeInterval)) {
            throw new IllegalArgumentException(
                "incomeInterval must be a strictly positive number of seconds, got: " + incomeInterval);
        }
        if (goalBalance < 0) {
            throw new IllegalArgumentException("goalBalance cannot be negative, got: " + goalBalance);
        }
    }

    /**
     * Tells whether the game has a goal to reach.
     * A {@link #goalBalance()} of {@code 0} means that the game never ends.
     *
     * @return {@code true} if {@link #goalBalance()} is greater than 0
     */
    public boolean hasGoal() {
        return goalBalance > 0;
    }
}

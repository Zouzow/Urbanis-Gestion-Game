package com.urbanis.model;

import java.util.Objects;

/**
 * Holds the settings of a game, as defined in the properties of the Tiled map.
 * <p>
 * The settings are created by the map loader and checked here, so that the rules
 * on valid values are written once, in the model. A {@code GameSettings} object
 * cannot be changed once created and can never hold an invalid value.
 */
public final class GameSettings {
    private final String mapName;
    private final int startingBalance;
    private final float incomeInterval;
    private final int goalBalance;

    /**
     * Creates the settings of a game after checking every value.
     *
     * @param mapName         the name of the map, shown to the player (may be empty)
     * @param startingBalance the golds the player has when the game starts (greater than or equal to 0)
     * @param incomeInterval  the time between two income payments, in seconds (strictly positive)
     * @param goalBalance     the golds to reach to win the game, or {@code 0} for a game without a goal
     * @throws NullPointerException     if {@code mapName} is {@code null}
     * @throws IllegalArgumentException if {@code startingBalance} or {@code goalBalance} is negative,
     *                                  or if {@code incomeInterval} is not a strictly positive, finite number
     */
    public GameSettings(String mapName, int startingBalance, float incomeInterval, int goalBalance) {
        this.mapName = Objects.requireNonNull(mapName, "mapName must not be null");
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
        this.startingBalance = startingBalance;
        this.incomeInterval = incomeInterval;
        this.goalBalance = goalBalance;
    }

    /**
     * Returns the name of the map, shown to the player.
     *
     * @return the map name, possibly empty
     */
    public String getMapName() {
        return mapName;
    }

    /**
     * Returns the initial gold balance defined for the map.
     *
     * @return the starting balance in golds
     */
    public int getStartingBalance() {
        return startingBalance;
    }

    /**
     * Returns the time between two income payments.
     *
     * @return the interval in seconds, strictly positive
     */
    public float getIncomeInterval() {
        return incomeInterval;
    }

    /**
     * Returns the golds to reach to win the game.
     *
     * @return the goal, or {@code 0} if the game has no goal
     * @see #hasGoal()
     */
    public int getGoalBalance() {
        return goalBalance;
    }

    /**
     * Tells whether the game has a goal to reach.
     * A {@link #getGoalBalance()} of {@code 0} means that the game never ends.
     *
     * @return {@code true} if {@link #getGoalBalance()} is greater than 0
     */
    public boolean hasGoal() {
        return goalBalance > 0;
    }
}

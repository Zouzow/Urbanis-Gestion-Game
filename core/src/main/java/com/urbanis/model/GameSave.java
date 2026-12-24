package com.urbanis.model;

import java.util.List;

/**
 * Holds the state of a game at a given moment: the gold, the elapsed time and the placed elements.
 * <p>
 * This class is the <b>memento</b> of the Memento pattern: {@link GameModel#save()} creates it and
 * {@link GameModel#restore(GameSave)} brings the game back to it, so the model needs no public setter.
 * It only keeps what changes during a game: the grounds, prices and settings come from Tiled.
 * <p>
 * A {@code GameSave} cannot be changed once created and does not follow the game that goes on.
 */
public final class GameSave {
    private final int balance;
    private final float timeSinceLastIncome;
    private final List<SavedElement> elements;

    /**
     * Creates a save after checking its values.
     *
     * @param balance             the gold of the player (greater than or equal to 0)
     * @param timeSinceLastIncome the time elapsed since the last income payment, in seconds
     * @param elements            the placed elements; on each tile, layer 1 must come before layer 2
     * @throws NullPointerException     if {@code elements} or one of its elements is {@code null}
     * @throws IllegalArgumentException if {@code balance} is negative, or if {@code timeSinceLastIncome}
     *                                  is negative, infinite or not a number
     */
    public GameSave(int balance, float timeSinceLastIncome, List<SavedElement> elements) {
        if (balance < 0) {
            throw new IllegalArgumentException("balance cannot be negative, got: " + balance);
        }
        // The negated comparison also rejects NaN, for which every comparison is false.
        if (!(timeSinceLastIncome >= 0) || Float.isInfinite(timeSinceLastIncome)) {
            throw new IllegalArgumentException(
                "timeSinceLastIncome must be a positive, finite number of seconds, got: " + timeSinceLastIncome);
        }
        this.balance = balance;
        this.timeSinceLastIncome = timeSinceLastIncome;
        this.elements = List.copyOf(elements);
    }

    /**
     * Returns the saved gold balance.
     *
     * @return the balance in golds
     */
    public int getBalance() {
        return balance;
    }

    /**
     * Returns the time elapsed since the last income payment.
     *
     * @return the time in seconds, greater than or equal to 0
     */
    public float getTimeSinceLastIncome() {
        return timeSinceLastIncome;
    }

    /**
     * Returns the placed elements, in the order in which they must be placed again.
     *
     * @return a read-only list
     */
    public List<SavedElement> getElements() {
        return elements;
    }
}

package com.urbanis.model.observer;

/**
 * Interface for objects that react when an Observable changes.
 */
public interface Observer {

    /**
     * Called when the observed object changes so the observer can read the new state.
     */
    void update();
}

package com.urbanis.model.observer;

/**
 * Implemented by classes that need to react when an Observable changes (like the views).
 */
public interface Observer {

    /**
     * Called after the model changes.
     * No data is passed: implementations should re-read the state they need from the model and never modify it.
     */
    void update();
}

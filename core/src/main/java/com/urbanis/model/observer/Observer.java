package com.urbanis.model.observer;

/**
 * Implemented by classes that need to react when an {@link Observable} changes
 * (such as the views).
 */
public interface Observer {

    /**
     * Called after the observed model changes.
     * No data is passed: implementations should re-read the state they need
     * from the model and never modify it.
     */
    void update();
}

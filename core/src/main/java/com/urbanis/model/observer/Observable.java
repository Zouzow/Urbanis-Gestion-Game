package com.urbanis.model.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for objects watched by {@link Observer} instances, such as
 * {@code GameModel}. Keeps the observer list and notifies them after a state change.
 */
public abstract class Observable {
    // Private instead of protected so subclasses cannot modify the list directly
    // or bypass the checks in addObserver; they only notify via notifyObservers().
    private final List<Observer> observers = new ArrayList<>();

    /**
     * Creates an observable with no registered observers.
     */
    protected Observable() {
    }

    /**
     * Adds an observer to the list. Ignores {@code null} and duplicates.
     *
     * @param observer the observer to add
     */
    public void addObserver(Observer observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Removes an observer from the list. Does nothing if {@code observer} is
     * {@code null} or not registered.
     *
     * @param observer the observer to remove
     */
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    /**
     * Calls {@link Observer#update()} on every registered observer.
     * Named {@code notifyObservers} instead of {@code notify} because
     * {@link Object#notify()} is already a {@code final} method in Java
     * (used for threads) and cannot be overridden.
     */
    protected void notifyObservers() {
        for (Observer observer : observers) {
            observer.update();
        }
    }
}

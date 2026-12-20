package com.urbanis.model.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for objects watched by Observers, like GameModel. Keeps the observer list
 * and notifies them after a state change. The list is private instead of protected so
 * subclasses cannot modify it directly or bypass the checks in addObserver; they only
 * trigger notifications through notifyObservers().
 */
public abstract class Observable {
    private final List<Observer> observers = new ArrayList<>();

    /**
     * Adds an observer to the list. Ignores null and duplicates.
     *
     * @param observer the observer to add
     */
    public void addObserver(Observer observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Removes an observer from the list. Does nothing if it is null or not registered.
     *
     * @param observer the observer to remove
     */
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    /**
     * Calls update() on every registered observer. Named notifyObservers instead of notify
     * because Object.notify() is already a final method in Java (used for threads) and
     * cannot be overridden.
     */
    protected void notifyObservers() {
        for (Observer observer : observers) {
            observer.update();
        }
    }
}

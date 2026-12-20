package com.urbanis.model.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps a list of observers and notifies them when something changes.
 */
public abstract class Observable {
    private final List<Observer> observers = new ArrayList<>();

    /**
     * Adds an observer if it is not null and not already in the list.
     *
     * @param observer the observer to add
     */
    public void addObserver(Observer observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Removes an observer from the list if present.
     *
     * @param observer the observer to remove
     */
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    /**
     * Calls update() on each registered observer.
     */
    protected void notifyObservers() {
        for (Observer observer : observers) {
            observer.update();
        }
    }
}

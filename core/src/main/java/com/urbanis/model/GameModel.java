package com.urbanis.model;

import com.urbanis.model.entity.PlaceableElement;
import com.urbanis.model.factory.PluggableFactory;
import com.urbanis.model.grid.GameMap;
import com.urbanis.model.observer.Observable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Holds the state of a game (map, gold, elapsed time) and applies its rules.
 * <p>
 * This class is the <b>model</b> of the MVC architecture and the <b>observed subject</b>
 * of the Observer pattern: after every change of state, it notifies its observers,
 * which then read the new state through the reading methods of this class.
 * It knows neither the views nor the controller, and does not depend on LibGDX.
 * <p>
 * Each rule stays with the object that owns it: an element checks its required ground
 * and infrastructure, a tile checks its layers, and {@link GameSettings} checks its values.
 * This class only adds what belongs to no one else: the player's gold and the passing of time.
 * New elements are built by cloning the prototypes of the {@link PluggableFactory}.
 * <p>
 * It is also the originator of the Memento pattern: a game is saved in a {@link GameSave}
 * and restored from it, without giving access to the map or to the gold.
 */
public class GameModel extends Observable {
    private GameMap map;
    private final PluggableFactory factory;
    private final GameSettings settings;
    private int balance;
    /** Time elapsed since the last income payment, in seconds. */
    private float timeSinceLastIncome;

    /**
     * Creates a game on the given map. The player starts with the starting balance of the settings.
     *
     * @param map      the grid of tiles to play on
     * @param factory  the factory holding one prototype per buildable element
     * @param settings the settings of the game
     * @throws NullPointerException if {@code map}, {@code factory} or {@code settings} is {@code null}
     */
    public GameModel(GameMap map, PluggableFactory factory, GameSettings settings) {
        this.map = Objects.requireNonNull(map, "map must not be null");
        this.factory = Objects.requireNonNull(factory, "factory must not be null");
        this.settings = Objects.requireNonNull(settings, "settings must not be null");
        this.balance = settings.getStartingBalance();
        this.timeSinceLastIncome = 0;
    }

    /**
     * Builds an element on a tile and deducts its price from the player's balance.
     * <p>
     * The construction succeeds exactly when {@link #isInside(int, int)}, {@link #canAfford(String)}
     * and {@link #canBuildAt(int, int, String)} are all {@code true}. If it is refused,
     * neither the map nor the balance changes, and observers are not notified.
     *
     * @param x  the column of the tile
     * @param y  the row of the tile
     * @param id the identifier of the element, as defined in Tiled
     * @return {@code true} if the element was built, {@code false} if the construction was refused
     * @throws NullPointerException     if {@code id} is {@code null}
     * @throws IllegalArgumentException if no element matches {@code id}
     */
    public boolean construct(int x, int y, String id) {
        // canAfford comes first so that an unknown id is always reported, even outside the map.
        if (!canAfford(id) || !isInside(x, y)) {
            return false;
        }
        PlaceableElement element = factory.build(id);
        // The tile checks the placement rules itself and changes nothing if they are not met.
        if (!map.getTile(x, y).place(element)) {
            return false;
        }
        balance -= element.getPrice();
        notifyObservers();
        return true;
    }

    /**
     * Destroys the highest occupied layer of a tile (layer 2 before layer 1).
     * Destroying is free and refunds nothing. The ground can never be destroyed.
     *
     * @param x the column of the tile
     * @param y the row of the tile
     * @return {@code true} if an element was destroyed, {@code false} if the tile is outside
     *         the map or if its layers 1 and 2 are empty
     */
    public boolean destroyTopLayer(int x, int y) {
        if (!isInside(x, y) || !map.getTile(x, y).destroyTopLayer()) {
            return false;
        }
        notifyObservers();
        return true;
    }

    /**
     * Advances the time of the game and pays the income of the map when it is due.
     * <p>
     * Each time the income interval of the settings has elapsed, the balance increases by the
     * income of the whole map. The time left over is kept for the next payment, so that the
     * payments stay regular whatever the duration of the frames. The balance never goes above
     * {@link Integer#MAX_VALUE}. Observers are notified once per call, and only if the balance changed.
     *
     * @param deltaSeconds the time elapsed since the previous call, in seconds
     * @throws IllegalArgumentException if {@code deltaSeconds} is negative, infinite or not a number
     */
    public void advanceTime(float deltaSeconds) {
        // The negated comparison also rejects NaN, for which every comparison is false.
        if (!(deltaSeconds >= 0) || Float.isInfinite(deltaSeconds)) {
            throw new IllegalArgumentException(
                "deltaSeconds must be a positive, finite number of seconds, got: " + deltaSeconds);
        }
        timeSinceLastIncome += deltaSeconds;
        // A long frame can cover several intervals. They are counted with a division, because
        // a loop would freeze the game if the interval set in Tiled were extremely short.
        double interval = settings.getIncomeInterval();
        double payments = Math.floor(timeSinceLastIncome / interval);
        timeSinceLastIncome = (float) Math.max(0, timeSinceLastIncome - payments * interval);

        // Capped, because an int that goes past its largest value becomes negative.
        int newBalance = (int) Math.min(Integer.MAX_VALUE, balance + payments * map.getTotalIncome());
        if (newBalance != balance) {
            balance = newBalance;
            notifyObservers();
        }
    }

    /**
     * Saves the current state of the game. The game is not changed, and the save does not
     * follow what happens next.
     *
     * @return the state of the game, to give back to {@link #restore(GameSave)}
     */
    public GameSave save() {
        List<SavedElement> elements = new ArrayList<>();
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                for (PlaceableElement element : map.getTile(x, y).getElements()) {
                    elements.add(new SavedElement(x, y, element.getId()));
                }
            }
        }
        return new GameSave(balance, timeSinceLastIncome, elements);
    }

    /**
     * Brings the game back to a saved state. The saved elements follow the same placement rules
     * as a construction made by the player, but are not paid again. Observers are notified once.
     * <p>
     * If the save does not fit this map, nothing changes and observers are not notified.
     *
     * @param save the state to restore
     * @throws NullPointerException     if {@code save} is {@code null}
     * @throws IllegalArgumentException if a saved element is unknown or cannot be placed on its tile
     */
    public void restore(GameSave save) {
        Objects.requireNonNull(save, "save must not be null");
        // Built aside, so that the current game is untouched if the save is refused.
        GameMap restoredMap = map.copyGrounds();
        for (SavedElement element : save.getElements()) {
            placeSavedElement(restoredMap, element);
        }
        map = restoredMap;
        balance = save.getBalance();
        timeSinceLastIncome = save.getTimeSinceLastIncome();
        notifyObservers();
    }

    private void placeSavedElement(GameMap target, SavedElement element) {
        int x = element.getX();
        int y = element.getY();
        // The tile checks the placement rules itself and changes nothing if they are not met.
        if (!target.isInside(x, y) || !target.getTile(x, y).place(factory.build(element.getId()))) {
            throw new IllegalArgumentException(
                "Cannot place '" + element.getId() + "' on tile (" + x + ", " + y + ") of this map.");
        }
    }

    /**
     * Tells whether a tile exists at the given coordinates.
     *
     * @param x the column of the tile
     * @param y the row of the tile
     * @return {@code true} if the coordinates are inside the map
     */
    public boolean isInside(int x, int y) {
        return map.isInside(x, y);
    }

    /**
     * Tells whether the player has enough gold to build an element.
     *
     * @param id the identifier of the element
     * @return {@code true} if the balance covers the price of the element
     * @throws NullPointerException     if {@code id} is {@code null}
     * @throws IllegalArgumentException if no element matches {@code id}
     */
    public boolean canAfford(String id) {
        return balance >= factory.getPrototype(id).getPrice();
    }

    /**
     * Tells whether an element can be placed on a tile according to the layer rules.
     * The player's gold is not taken into account: see {@link #canAfford(String)}.
     *
     * @param x  the column of the tile
     * @param y  the row of the tile
     * @param id the identifier of the element
     * @return {@code true} if the tile is inside the map and accepts the element
     * @throws NullPointerException     if {@code id} is {@code null}
     * @throws IllegalArgumentException if no element matches {@code id}
     */
    public boolean canBuildAt(int x, int y, String id) {
        // The prototype is only read, so there is no need to clone it.
        PlaceableElement prototype = factory.getPrototype(id);
        return isInside(x, y) && map.getTile(x, y).canPlace(prototype);
    }

    /**
     * Tells whether the player has reached the goal of the game.
     * A game without a goal never reaches it. The game goes on once the goal is reached.
     *
     * @return {@code true} if the game has a goal and the balance has reached it
     */
    public boolean isGoalReached() {
        return settings.hasGoal() && balance >= settings.getGoalBalance();
    }

    /**
     * Returns the player's current gold balance.
     *
     * @return the current balance in golds
     */
    public int getBalance() {
        return balance;
    }

    /**
     * Returns the golds to reach to win the game.
     *
     * @return the goal, or {@code 0} if the game has no goal
     */
    public int getGoalBalance() {
        return settings.getGoalBalance();
    }

    /**
     * Returns the name of the map, shown to the player.
     *
     * @return the map name, possibly empty
     */
    public String getMapName() {
        return settings.getMapName();
    }

    /**
     * Returns the width of the map in tiles.
     *
     * @return the map width
     */
    public int getMapWidth() {
        return map.getWidth();
    }

    /**
     * Returns the height of the map in tiles.
     *
     * @return the map height
     */
    public int getMapHeight() {
        return map.getHeight();
    }

    /**
     * Returns the ground of a tile (layer 0).
     *
     * @param x the column of the tile
     * @param y the row of the tile
     * @return the ground identifier, as defined in Tiled
     * @throws IndexOutOfBoundsException if the coordinates are outside the map
     */
    public String getGround(int x, int y) {
        return map.getTile(x, y).getGround();
    }

    /**
     * Returns the element placed on a layer of a tile.
     * The element cannot be modified, so it is safe to return it to the view.
     *
     * @param x     the column of the tile
     * @param y     the row of the tile
     * @param layer the buildable layer ({@code 1} or {@code 2})
     * @return the element on that layer, or {@code null} if the layer is empty
     * @throws IndexOutOfBoundsException if the coordinates are outside the map
     * @throws IllegalArgumentException  if the layer does not exist
     */
    public PlaceableElement getElement(int x, int y, int layer) {
        return map.getTile(x, y).getElement(layer);
    }

    /**
     * Returns the buildable elements, in the order of the tileset, for the construction menu.
     *
     * @return a read-only view of the prototypes
     */
    public Collection<PlaceableElement> getPrototypes() {
        return factory.getPrototypes();
    }
}

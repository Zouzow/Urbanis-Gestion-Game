package com.urbanis.model;

import com.urbanis.model.entity.IncomeElement;
import com.urbanis.model.entity.Infrastructure;
import com.urbanis.model.entity.NonIncomeElement;
import com.urbanis.model.entity.PlaceableElement;
import com.urbanis.model.factory.PluggableFactory;
import com.urbanis.model.grid.GameMap;
import com.urbanis.model.grid.Tile;
import com.urbanis.model.observer.Observer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Unit tests for {@link GameModel}.
 * <p>
 * The map is a 2x2 grid where every tile is land, except {@code (0, 1)} which is water.
 */
class GameModelTest {
    private final float interval = 2f;

    private PluggableFactory factory;
    private GameModel model;
    private CountingObserver observer;

    /** Counts the notifications received from the model. */
    private class CountingObserver implements Observer {
        private int updates;

        @Override
        public void update() {
            updates++;
        }
    }

    @BeforeEach
    void setUp() {
        factory = new PluggableFactory();
        factory.addPrototype(new Infrastructure("CONCRETE", 10, "LAND"));
        factory.addPrototype(new Infrastructure("BRIDGE", 20, "WATER"));
        factory.addPrototype(new NonIncomeElement("FIELD", 5, "LAND", "EMPTY"));
        factory.addPrototype(new IncomeElement("HOUSE", 30, "LAND", "CONCRETE", 4));
        model = createModel(100, 200);
        observer = new CountingObserver();
        model.addObserver(observer);
    }

    private GameModel createModel(int startingBalance, int goalBalance) {
        Tile[][] tiles = {
            {new Tile("LAND"), new Tile("WATER")},
            {new Tile("LAND"), new Tile("LAND")}
        };
        return new GameModel(new GameMap(tiles), factory,
            new GameSettings("Test", startingBalance, interval, goalBalance));
    }

    private void buildHouseAt(int x, int y) {
        Assertions.assertTrue(model.construct(x, y, "CONCRETE"));
        Assertions.assertTrue(model.construct(x, y, "HOUSE"));
    }

    // Creation

    @Test
    void startsWithTheStartingBalance() {
        Assertions.assertEquals(100, model.getBalance());
    }

    @Test
    void constructorRejectsNullArguments() {
        GameMap map = new GameMap(new Tile[][] {{new Tile("LAND")}});
        GameSettings settings = new GameSettings("Test", 0, 1f, 0);

        Assertions.assertThrows(NullPointerException.class, () -> new GameModel(null, factory, settings));
        Assertions.assertThrows(NullPointerException.class, () -> new GameModel(map, null, settings));
        Assertions.assertThrows(NullPointerException.class, () -> new GameModel(map, factory, null));
    }

    // Successful construction

    @Test
    void constructPlacesTheElementOnItsLayer() {
        Assertions.assertTrue(model.construct(0, 0, "CONCRETE"));

        Assertions.assertEquals("CONCRETE", model.getElement(0, 0, 1).getId());
        Assertions.assertNull(model.getElement(0, 0, 2));
    }

    @Test
    void constructDeductsThePrice() {
        buildHouseAt(0, 0);

        Assertions.assertEquals(100 - 10 - 30, model.getBalance());
    }

    @Test
    void constructNotifiesObserversOnce() {
        model.construct(0, 0, "CONCRETE");

        Assertions.assertEquals(1, observer.updates);
    }

    @Test
    void removedObserverIsNoLongerNotified() {
        model.removeObserver(observer);

        model.construct(0, 0, "CONCRETE");

        Assertions.assertEquals(0, observer.updates);
    }

    @Test
    void eachConstructionPlacesANewCopyOfThePrototype() {
        model.construct(0, 0, "CONCRETE");
        model.construct(1, 0, "CONCRETE");

        PlaceableElement first = model.getElement(0, 0, 1);
        PlaceableElement second = model.getElement(1, 0, 1);
        Assertions.assertNotSame(first, second);
        Assertions.assertNotSame(factory.getPrototype("CONCRETE"), first);
    }

    @Test
    void constructSucceedsWithExactlyThePrice() {
        model = createModel(10, 0);

        Assertions.assertTrue(model.construct(0, 0, "CONCRETE"));
        Assertions.assertEquals(0, model.getBalance());
    }

    // Refused construction: nothing changes and nobody is notified

    private void assertRefused(int x, int y, String id) {
        int balanceBefore = model.getBalance();
        int updatesBefore = observer.updates;

        Assertions.assertFalse(model.construct(x, y, id));
        Assertions.assertEquals(balanceBefore, model.getBalance());
        Assertions.assertEquals(updatesBefore, observer.updates);
    }

    @Test
    void constructIsRefusedOutsideTheMap() {
        assertRefused(-1, 0, "CONCRETE");
        assertRefused(2, 0, "CONCRETE");
        assertRefused(0, 2, "CONCRETE");
    }

    @Test
    void constructIsRefusedWithoutEnoughGold() {
        model = createModel(19, 0);
        model.addObserver(observer);

        assertRefused(0, 1, "BRIDGE");
        Assertions.assertNull(model.getElement(0, 1, 1));
    }

    @Test
    void constructIsRefusedOnTheWrongGround() {
        assertRefused(0, 0, "BRIDGE");
        Assertions.assertNull(model.getElement(0, 0, 1));
    }

    @Test
    void constructIsRefusedWithoutTheRequiredInfrastructure() {
        assertRefused(0, 0, "HOUSE");
        Assertions.assertNull(model.getElement(0, 0, 2));
    }

    @Test
    void constructIsRefusedOnAnOccupiedLayer() {
        model.construct(0, 0, "CONCRETE");

        assertRefused(0, 0, "CONCRETE");
    }

    @Test
    void nothingCanBeBuiltUnderAnElement() {
        model.construct(0, 0, "FIELD");

        assertRefused(0, 0, "CONCRETE");
        Assertions.assertNull(model.getElement(0, 0, 1));
    }

    @Test
    void constructRejectsAnUnknownIdEvenOutsideTheMap() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> model.construct(0, 0, "CASTLE"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> model.construct(-1, -1, "CASTLE"));
    }

    @Test
    void constructRejectsANullId() {
        Assertions.assertThrows(NullPointerException.class, () -> model.construct(0, 0, null));
    }

    // Destruction

    @Test
    void destroyTopLayerRemovesLayerTwoBeforeLayerOne() {
        buildHouseAt(0, 0);

        Assertions.assertTrue(model.destroyTopLayer(0, 0));
        Assertions.assertNull(model.getElement(0, 0, 2));
        Assertions.assertEquals("CONCRETE", model.getElement(0, 0, 1).getId());

        Assertions.assertTrue(model.destroyTopLayer(0, 0));
        Assertions.assertNull(model.getElement(0, 0, 1));
    }

    @Test
    void destroyTopLayerIsFreeAndRefundsNothing() {
        model.construct(0, 0, "CONCRETE");
        int balanceBefore = model.getBalance();

        model.destroyTopLayer(0, 0);

        Assertions.assertEquals(balanceBefore, model.getBalance());
    }

    @Test
    void destroyTopLayerNotifiesObserversOnSuccess() {
        model.construct(0, 0, "CONCRETE");
        int updatesBefore = observer.updates;

        model.destroyTopLayer(0, 0);

        Assertions.assertEquals(updatesBefore + 1, observer.updates);
    }

    @Test
    void destroyTopLayerIsRefusedOnAnEmptyTileOrOutsideTheMap() {
        Assertions.assertFalse(model.destroyTopLayer(0, 0));
        Assertions.assertFalse(model.destroyTopLayer(5, 5));
        Assertions.assertEquals("LAND", model.getGround(0, 0));
        Assertions.assertEquals(0, observer.updates);
    }

    // Time and income

    @Test
    void noIncomeIsPaidBeforeTheInterval() {
        buildHouseAt(0, 0);
        int balanceBefore = model.getBalance();

        model.advanceTime(1.5f);

        Assertions.assertEquals(balanceBefore, model.getBalance());
    }

    @Test
    void incomeIsPaidWhenTheIntervalElapses() {
        buildHouseAt(0, 0);
        int balanceBefore = model.getBalance();

        model.advanceTime(interval);

        Assertions.assertEquals(balanceBefore + 4, model.getBalance());
    }

    @Test
    void smallTimeStepsAddUp() {
        buildHouseAt(0, 0);
        int balanceBefore = model.getBalance();

        for (int i = 0; i < 4; i++) {
            model.advanceTime(0.5f);
        }

        Assertions.assertEquals(balanceBefore + 4, model.getBalance());
    }

    @Test
    void aLongTimeStepPaysSeveralIntervalsAndKeepsTheTimeLeftOver() {
        buildHouseAt(0, 0);
        int balanceBefore = model.getBalance();

        model.advanceTime(5f);
        Assertions.assertEquals(balanceBefore + 2 * 4, model.getBalance());

        // 1 second was left over: 1 more second completes the third interval.
        model.advanceTime(1f);
        Assertions.assertEquals(balanceBefore + 3 * 4, model.getBalance());
    }

    @Test
    void incomeOfEveryTileIsPaid() {
        buildHouseAt(0, 0);
        buildHouseAt(1, 0);
        int balanceBefore = model.getBalance();

        model.advanceTime(interval);

        Assertions.assertEquals(balanceBefore + 2 * 4, model.getBalance());
    }

    @Test
    void advanceTimeNotifiesOncePerCallWhenIncomeIsPaid() {
        buildHouseAt(0, 0);
        int updatesBefore = observer.updates;

        model.advanceTime(3 * interval);

        Assertions.assertEquals(updatesBefore + 1, observer.updates);
    }

    @Test
    void advanceTimeDoesNotNotifyWithoutIncome() {
        model.advanceTime(10 * interval);

        Assertions.assertEquals(100, model.getBalance());
        Assertions.assertEquals(0, observer.updates);
    }

    @Test
    void advanceTimeAcceptsZero() {
        model.advanceTime(0f);

        Assertions.assertEquals(100, model.getBalance());
    }

    @Test
    void aTinyIncomeIntervalDoesNotFreezeTheGame() {
        GameModel fastModel = new GameModel(new GameMap(new Tile[][] {{new Tile("LAND")}}), factory,
            new GameSettings("Test", 100, 1e-10f, 0));

        Assertions.assertTimeoutPreemptively(Duration.ofSeconds(2), () -> fastModel.advanceTime(0.016f));
    }

    @Test
    void theBalanceStopsAtTheLargestIntegerInsteadOfBecomingNegative() {
        factory.addPrototype(new IncomeElement("MINT", 0, "LAND", "EMPTY", 2_000_000_000));
        Assertions.assertTrue(model.construct(0, 0, "MINT"));
        Assertions.assertTrue(model.construct(1, 0, "MINT"));

        model.advanceTime(interval);
        Assertions.assertEquals(Integer.MAX_VALUE, model.getBalance());

        int updatesBefore = observer.updates;
        model.advanceTime(interval);
        Assertions.assertEquals(Integer.MAX_VALUE, model.getBalance());
        Assertions.assertEquals(updatesBefore, observer.updates);
    }

    @Test
    void advanceTimeRejectsANegativeInfiniteOrInvalidTime() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> model.advanceTime(-1f));
        Assertions.assertThrows(IllegalArgumentException.class, () -> model.advanceTime(Float.NaN));
        Assertions.assertThrows(IllegalArgumentException.class, () -> model.advanceTime(Float.POSITIVE_INFINITY));
    }

    // Goal

    @Test
    void aGameWithoutGoalNeverReachesIt() {
        model = createModel(1000, 0);

        Assertions.assertFalse(model.isGoalReached());
    }

    @Test
    void goalIsReachedWhenTheBalanceEqualsIt() {
        Assertions.assertFalse(createModel(199, 200).isGoalReached());
        Assertions.assertTrue(createModel(200, 200).isGoalReached());
    }

    @Test
    void goalIsReachedThroughIncomeAndTheGameGoesOn() {
        model = createModel(200, 204);
        buildHouseAt(0, 0);
        Assertions.assertFalse(model.isGoalReached());

        for (int i = 0; i < 11; i++) {
            model.advanceTime(interval);
        }

        Assertions.assertTrue(model.isGoalReached());
        Assertions.assertTrue(model.construct(1, 0, "CONCRETE"));
    }

    // Questions

    @Test
    void questionsMatchTheResultOfConstruct() {
        Assertions.assertTrue(model.isInside(0, 0));
        Assertions.assertTrue(model.canAfford("HOUSE"));
        Assertions.assertFalse(model.canBuildAt(0, 0, "HOUSE"));

        model.construct(0, 0, "CONCRETE");

        Assertions.assertTrue(model.canBuildAt(0, 0, "HOUSE"));
        Assertions.assertTrue(model.construct(0, 0, "HOUSE"));
    }

    @Test
    void canAffordComparesTheBalanceWithThePrice() {
        model = createModel(29, 0);

        Assertions.assertTrue(model.canAfford("BRIDGE"));
        Assertions.assertFalse(model.canAfford("HOUSE"));
    }

    @Test
    void canBuildAtIsFalseOutsideTheMap() {
        Assertions.assertFalse(model.isInside(2, 2));
        Assertions.assertFalse(model.canBuildAt(2, 2, "CONCRETE"));
    }

    @Test
    void canBuildAtDoesNotDependOnGold() {
        model = createModel(0, 0);

        Assertions.assertTrue(model.canBuildAt(0, 0, "CONCRETE"));
    }

    @Test
    void questionsRejectAnUnknownId() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> model.canAfford("CASTLE"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> model.canBuildAt(-1, -1, "CASTLE"));
    }

    @Test
    void questionsChangeNothing() {
        model.canAfford("CONCRETE");
        model.canBuildAt(0, 0, "CONCRETE");
        model.isGoalReached();

        Assertions.assertEquals(100, model.getBalance());
        Assertions.assertNull(model.getElement(0, 0, 1));
        Assertions.assertEquals(0, observer.updates);
    }

    // Reading the state

    @Test
    void readsTheSettings() {
        Assertions.assertEquals("Test", model.getMapName());
        Assertions.assertEquals(200, model.getGoalBalance());
    }

    @Test
    void readsTheMap() {
        Assertions.assertEquals(2, model.getMapWidth());
        Assertions.assertEquals(2, model.getMapHeight());
        Assertions.assertEquals("LAND", model.getGround(0, 0));
        Assertions.assertEquals("WATER", model.getGround(0, 1));
        Assertions.assertNull(model.getElement(1, 1, 2));
    }

    @Test
    void readingOutsideTheMapOrAnUnknownLayerFails() {
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> model.getGround(2, 0));
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> model.getElement(0, -1, 1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> model.getElement(0, 0, 3));
    }

    @Test
    void getPrototypesKeepsTheOrderAndCannotBeModified() {
        List<String> ids = new ArrayList<>();
        for (PlaceableElement prototype : model.getPrototypes()) {
            ids.add(prototype.getId());
        }
        Collection<PlaceableElement> prototypes = model.getPrototypes();

        Assertions.assertEquals(List.of("CONCRETE", "BRIDGE", "FIELD", "HOUSE"), ids);
        Assertions.assertThrows(UnsupportedOperationException.class, () -> prototypes.clear());
    }

    // Saving and restoring

    @Test
    void restoreBringsBackTheMapTheGoldAndTheTime() {
        buildHouseAt(0, 0);
        model.advanceTime(1.5f);
        GameSave save = model.save();
        // An income is paid, so the gold and the elapsed time both change.
        model.advanceTime(0.5f);
        model.destroyTopLayer(0, 0);
        model.destroyTopLayer(0, 0);
        model.construct(1, 1, "FIELD");

        model.restore(save);

        Assertions.assertEquals("CONCRETE", model.getElement(0, 0, 1).getId());
        Assertions.assertEquals("HOUSE", model.getElement(0, 0, 2).getId());
        Assertions.assertNull(model.getElement(1, 1, 2));
        Assertions.assertEquals(60, model.getBalance());
        // 1.5 of the 2 seconds had already elapsed when the game was saved.
        model.advanceTime(0.5f);
        Assertions.assertEquals(64, model.getBalance());
    }

    @Test
    void aSaveDoesNotChangeWithTheGame() {
        model.construct(0, 0, "CONCRETE");
        GameSave save = model.save();

        model.construct(0, 0, "HOUSE");

        Assertions.assertEquals(90, save.getBalance());
        Assertions.assertEquals(1, save.getElements().size());
    }

    @Test
    void restoreNotifiesObserversOnce() {
        GameSave save = model.save();

        model.restore(save);

        Assertions.assertEquals(1, observer.updates);
    }

    @Test
    void aSaveThatDoesNotFitTheMapIsRefusedAndChangesNothing() {
        model.construct(0, 0, "CONCRETE");
        List<SavedElement> refusedElements = List.of(
            new SavedElement(0, 1, "FIELD"),    // on water
            new SavedElement(5, 5, "FIELD"),    // outside the map
            new SavedElement(1, 1, "HOUSE"),    // without concrete
            new SavedElement(1, 1, "UNKNOWN"));

        for (SavedElement refused : refusedElements) {
            // The first element is valid: it must not be kept either.
            GameSave save = new GameSave(999, 0f, List.of(new SavedElement(1, 0, "FIELD"), refused));
            Assertions.assertThrows(IllegalArgumentException.class, () -> model.restore(save));
        }

        Assertions.assertThrows(NullPointerException.class, () -> model.restore(null));
        Assertions.assertEquals("CONCRETE", model.getElement(0, 0, 1).getId());
        Assertions.assertNull(model.getElement(1, 0, 2));
        Assertions.assertEquals(90, model.getBalance());
        Assertions.assertEquals(1, observer.updates);
    }
}

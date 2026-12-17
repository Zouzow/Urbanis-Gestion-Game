package com.urbanis.model.factory;

import com.urbanis.model.entity.IncomeElement;
import com.urbanis.model.entity.Infrastructure;
import com.urbanis.model.entity.NonIncomeElement;
import com.urbanis.model.entity.PlaceableElement;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Unit tests for {@link PluggableFactory}.
 */
class PluggableFactoryTest {
    private PluggableFactory factory;
    private Infrastructure concrete;
    private IncomeElement farm;
    private NonIncomeElement road;

    @BeforeEach
    void setUp() {
        factory = new PluggableFactory();
        concrete = new Infrastructure("CONCRETE", 10, "LAND");
        farm = new IncomeElement("FARM", 30, "LAND", "EMPTY", 5);
        road = new NonIncomeElement("ROAD_LAND", 5, "LAND", "CONCRETE");
        factory.addPrototype(concrete);
        factory.addPrototype(farm);
        factory.addPrototype(road);
    }

    @Test
    void buildReturnsANewInstanceWithTheSameValues() {
        PlaceableElement built = factory.build("FARM");

        Assertions.assertNotSame(farm, built);
        Assertions.assertEquals(farm.getId(), built.getId());
        Assertions.assertEquals(farm.getPrice(), built.getPrice());
        Assertions.assertEquals(farm.getTargetLayer(), built.getTargetLayer());
        Assertions.assertEquals(farm.getRequiredGround(), built.getRequiredGround());
        Assertions.assertEquals(farm.getRequiredInfra(), built.getRequiredInfra());
    }

    @Test
    void buildKeepsTheConcreteClassAndItsBehaviour() {
        PlaceableElement built = factory.build("FARM");

        Assertions.assertEquals(IncomeElement.class, built.getClass());
        Assertions.assertEquals(5, built.getIncome());
    }

    @Test
    void eachBuildReturnsADistinctInstance() {
        Assertions.assertNotSame(factory.build("ROAD_LAND"), factory.build("ROAD_LAND"));
    }

    @Test
    void buildRejectsAnUnknownId() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> factory.build("CASTLE"));
    }

    @Test
    void buildRejectsANullId() {
        Assertions.assertThrows(NullPointerException.class, () -> factory.build(null));
    }

    @Test
    void addPrototypeRejectsADuplicateIdAndKeepsTheFirstPrototype() {
        Infrastructure duplicate = new Infrastructure("CONCRETE", 99, "LAND");

        Assertions.assertThrows(IllegalArgumentException.class, () -> factory.addPrototype(duplicate));
        Assertions.assertSame(concrete, factory.getPrototype("CONCRETE"));
    }

    @Test
    void addPrototypeRejectsNull() {
        Assertions.assertThrows(NullPointerException.class, () -> factory.addPrototype(null));
    }

    @Test
    void getPrototypeReturnsTheRegisteredPrototype() {
        Assertions.assertSame(road, factory.getPrototype("ROAD_LAND"));
    }

    @Test
    void getPrototypeRejectsAnUnknownId() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> factory.getPrototype("CASTLE"));
    }

    @Test
    void getPrototypesKeepsTheInsertionOrder() {
        List<PlaceableElement> expected = new ArrayList<>();
        expected.add(concrete);
        expected.add(farm);
        expected.add(road);

        Assertions.assertEquals(expected, new ArrayList<>(factory.getPrototypes()));
    }

    @Test
    void getPrototypesCannotBeModified() {
        Collection<PlaceableElement> prototypes = factory.getPrototypes();

        Assertions.assertThrows(UnsupportedOperationException.class, () -> prototypes.clear());
    }
}

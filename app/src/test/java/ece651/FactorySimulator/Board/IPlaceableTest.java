package ece651.FactorySimulator.Board;

import ece651.FactorySimulator.Board.Visitors.IPlaceableVisitor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IPlaceableTest {
    @Test
    void placeableIsNotConnectableByDefault() {
        IPlaceable placeable = new IPlaceable() {
            @Override
            public Coordinate getCoordinate() {
                return new Coordinate(0, 0);
            }

            @Override
            public void addToBoard(SimulationBoard board) {
            }

            @Override
            public void accept(IPlaceableVisitor visitor) {
            }
        };
        assertFalse(placeable.isConnectable());
    }

    @Test
    void placeableGetConnectableReturnsNullByDefault() {
        IPlaceable placeable = new IPlaceable() {
            @Override
            public Coordinate getCoordinate() {
                return new Coordinate(0, 0);
            }

            @Override
            public void addToBoard(SimulationBoard board) {
            }

            @Override
            public void accept(IPlaceableVisitor visitor) {
            }
        };
        assertNull(placeable.getConnectable());
    }
}
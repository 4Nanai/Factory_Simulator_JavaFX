package ece651.FactorySimulator.Board;

import ece651.FactorySimulator.Board.Visitors.IPlaceableVisitor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IPlaceableTest {
    @Test
    void placeableCannotFlowThroughAnyCoordinate() {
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
        assertFalse(placeable.canFlowThrough(new Coordinate(1, 1)));
    }

    @Test
    void placeableConnectToPlaceableDoesNothing() {
        IPlaceable placeable1 = new IPlaceable() {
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
        IPlaceable placeable2 = new IPlaceable() {
            @Override
            public Coordinate getCoordinate() {
                return new Coordinate(1, 1);
            }

            @Override
            public void addToBoard(SimulationBoard board) {
            }

            @Override
            public void accept(IPlaceableVisitor visitor) {
            }
        };
        placeable1.connectToPlaceable(placeable2);
        // No assertions needed as the default implementation does nothing
    }

    @Test
    void placeableCopyOfReturnsNull() {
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
        assertNull(placeable.copyOf());
    }
}
package ece651.FactorySimulator.Board;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoordinateTest {
    @Test
    void coordinateCreation() {
        Coordinate coord = new Coordinate(5, 10);
        assertEquals(5, coord.getRow());
        assertEquals(10, coord.getColumn());
    }

    @Test
    void coordinateAdditionWithIntegers() {
        Coordinate coord1 = new Coordinate(5, 10);
        Coordinate result = coord1.add(3, 4);
        assertEquals(new Coordinate(8, 14), result);
    }

    @Test
    void coordinateAdditionWithCoordinate() {
        Coordinate coord1 = new Coordinate(5, 10);
        Coordinate coord2 = new Coordinate(3, 4);
        Coordinate result = coord1.add(coord2);
        assertEquals(new Coordinate(8, 14), result);
    }

    @Test
    void coordinateEquality() {
        Coordinate coord1 = new Coordinate(5, 10);
        Coordinate coord2 = new Coordinate(5, 10);
        assertEquals(coord1, coord2);
    }

    @Test
    void coordinateInequality() {
        Coordinate coord1 = new Coordinate(5, 10);
        Coordinate coord2 = new Coordinate(6, 10);
        assertNotEquals(coord1, coord2);
    }

    @Test
    void coordinateToString() {
        Coordinate coord = new Coordinate(5, 10);
        assertEquals("(5, 10)", coord.toString());
    }

    @Test
    void coordinateHashCode() {
        Coordinate coord1 = new Coordinate(5, 10);
        Coordinate coord2 = new Coordinate(5, 10);
        assertEquals(coord1.hashCode(), coord2.hashCode());
    }

    @Test
    void coordinateNotEqualToNull() {
        Coordinate coord = new Coordinate(5, 10);
        assertNotEquals(null, coord);
    }

    @Test
    void coordinateNotEqualToDifferentClass() {
        Coordinate coord = new Coordinate(5, 10);
        String differentClassObject = "Not a Coordinate";
        assertNotEquals(coord, differentClassObject);
    }

    @Test
    void testInvalidFromString() {
        assertThrows(IllegalArgumentException.class, () -> Coordinate.fromString("invalid"));
        assertEquals(new Coordinate(1, 1), Coordinate.fromString("(1, 1)"));
    }
}
package ece651.FactorySimulator.Routes;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.IPlaceable;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class RouteTest {
    @Test
    void testRouteInit() {
        Route route = new Route();
        assertThrows(NullPointerException.class, () -> route.canFlowThrough(new Coordinate(0, 1)));
    }

    @Test
    void testBuildingConnection() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Route route = new Route(new Coordinate(5, 4), simulationBoard);
        RouteFlow routeDirection = route.getRouteDirection();
        assertTrue(routeDirection.isEAST_IN());
        assertTrue(routeDirection.isEAST_OUT());
        assertFalse(routeDirection.isNORTH_IN());
        assertFalse(routeDirection.isNORTH_OUT());
        assertFalse(routeDirection.isSOUTH_IN());
        assertFalse(routeDirection.isSOUTH_OUT());
        assertFalse(routeDirection.isWEST_IN());
        assertFalse(routeDirection.isWEST_OUT());
        Route route1 = new Route(new Coordinate(5, 6), simulationBoard);
        Route route2 = new Route(new Coordinate(4, 5), simulationBoard);
        Route route3 = new Route(new Coordinate(6, 5), simulationBoard);
        assertTrue(route1.getRouteDirection().isWEST_IN());
        assertTrue(route1.getRouteDirection().isWEST_OUT());
        assertTrue(route2.getRouteDirection().isSOUTH_IN());
        assertTrue(route2.getRouteDirection().isSOUTH_OUT());
        assertTrue(route3.getRouteDirection().isNORTH_IN());
        assertTrue(route3.getRouteDirection().isNORTH_OUT());
    }

    @Test
    void testRouteStackable() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Route route54 = new Route(new Coordinate(5, 4), simulationBoard);
        Route route53 = new Route(new Coordinate(5, 3), simulationBoard);
        route53.connectToPlaceable(route54);
        RouteFlow routeDirection53 = route53.getRouteDirection();
        assertTrue(routeDirection53.isEAST_IN());
        RouteFlow routeDirection54 = route54.getRouteDirection();
        assertTrue(routeDirection54.isWEST_OUT());
        IPlaceable building = new Building();
        building.canFlowThrough(new Coordinate(0 ,0));
    }

    @Test
    void testNotStackable() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Route route54 = new Route(new Coordinate(5, 4), simulationBoard);
        Route route53 = new Route(new Coordinate(5, 3), simulationBoard);
        route53.connectToPlaceable(route54);
        assertFalse(() -> route54.canFlowThrough(route53.getCoordinate()));
        assertTrue(() -> route53.canFlowThrough(new Coordinate(5, 2)));
        assertThrows(IllegalArgumentException.class, () -> route53.canFlowThrough(new Coordinate(4, 4)));
        assertThrows(IllegalArgumentException.class, () -> route54.canFlowThrough(route54.getCoordinate()));
        Route route56 = new Route(new Coordinate(5, 6), simulationBoard);
        assertThrows(IllegalArgumentException.class, () -> route56.connectToPlaceable(route54));
    }

    @Test
    void testInvalidConnect() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Route route54 = new Route(new Coordinate(5, 4), simulationBoard);
        assertThrows(IllegalArgumentException.class, () -> route54.connectToPlaceable(route54));
        route54.addToBoard(simulationBoard);
        assertEquals(route54, simulationBoard.getPlaceableAt(route54.getCoordinate()));
    }

    @Test
    void testConnectionTowards() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        IPlaceable route55 = new Route(new Coordinate(5, 5), simulationBoard);
        IPlaceable route54 = new Route(new Coordinate(5, 4), simulationBoard);
        IPlaceable route56 = new Route(new Coordinate(5, 6), simulationBoard);
        IPlaceable route45 = new Route(new Coordinate(4, 5), simulationBoard);
        IPlaceable route65 = new Route(new Coordinate(6, 5), simulationBoard);
        Route route55Copy1 = (Route) route55.copyOf();
        assertDoesNotThrow(() -> route55Copy1.connectToPlaceable(route54.copyOf()));
        assertDoesNotThrow(() -> route55Copy1.connectToPlaceable(route56.copyOf()));
        assertDoesNotThrow(() -> route55Copy1.connectToPlaceable(route45.copyOf()));
        assertEquals(3, route55Copy1.getInDegree());
        assertEquals(1, route55Copy1.getOutDegree());
        assertFalse(route55Copy1.canFlowThrough(route65.getCoordinate()));
        Route route55Copy2 = (Route) route55.copyOf();
        assertDoesNotThrow(() -> route55Copy2.connectToPlaceable(route45.copyOf()));
        assertDoesNotThrow(() -> route55Copy2.connectToPlaceable(route65.copyOf()));
        assertDoesNotThrow(() -> route55Copy2.connectToPlaceable(route54.copyOf()));
        assertEquals(3, route55Copy2.getInDegree());
        assertEquals(1, route55Copy2.getOutDegree());
        assertFalse(route55Copy2.canFlowThrough(route56.getCoordinate()));
        Route route55Copy3 = (Route) route55.copyOf();
        assertDoesNotThrow(() -> route55Copy3.connectToPlaceable(route56.copyOf()));
        assertDoesNotThrow(() -> route55Copy3.connectToPlaceable(route65.copyOf()));
        assertDoesNotThrow(() -> route55Copy3.connectToPlaceable(route45.copyOf()));
        assertEquals(3, route55Copy3.getInDegree());
        assertEquals(1, route55Copy3.getOutDegree());
        assertFalse(route55Copy3.canFlowThrough(route54.getCoordinate()));
        Route route55Copy4 = (Route) route55.copyOf();
        assertDoesNotThrow(() -> route55Copy4.connectToPlaceable(route54.copyOf()));
        assertDoesNotThrow(() -> route55Copy4.connectToPlaceable(route56.copyOf()));
        assertDoesNotThrow(() -> route55Copy4.connectToPlaceable(route65.copyOf()));
        assertEquals(3, route55Copy4.getInDegree());
        assertEquals(1, route55Copy4.getOutDegree());
        assertFalse(route55Copy4.canFlowThrough(route45.getCoordinate()));
    }

    @Test
    void testCopyOf() {
        IPlaceable route1 = new Route(new Coordinate(5, 4), null);
        IPlaceable route2 = route1.copyOf();
        assertNotNull(route2);
        assertEquals(route1, route2);
    }

    @Test
    void routeCanFlowThroughAdjacentCoordinates() {
        Route route = new Route(new Coordinate(5, 5), null);
        assertTrue(route.canFlowThrough(new Coordinate(5, 4))); // West
        assertTrue(route.canFlowThrough(new Coordinate(5, 6))); // East
        assertTrue(route.canFlowThrough(new Coordinate(4, 5))); // North
        assertTrue(route.canFlowThrough(new Coordinate(6, 5))); // South
    }

    @Test
    void routeCannotFlowThroughNonAdjacentCoordinates() {
        Route route = new Route(new Coordinate(5, 5), null);
        assertThrows(IllegalArgumentException.class, () -> route.canFlowThrough(new Coordinate(5, 7)));
        assertThrows(IllegalArgumentException.class, () -> route.canFlowThrough(new Coordinate(7, 5)));
        assertThrows(IllegalArgumentException.class, () -> route.canFlowThrough(new Coordinate(4, 4)));
    }

    @Test
    void routeCannotFlowThroughItself() {
        Route route = new Route(new Coordinate(5, 5), null);
        assertThrows(IllegalArgumentException.class, () -> route.canFlowThrough(new Coordinate(5, 5)));
    }

    @Test
    void routeConnectsToAdjacentRoute() {
        Route route1 = new Route(new Coordinate(5, 5), null);
        Route route2 = new Route(new Coordinate(5, 4), null);
        route1.connectToPlaceable(route2);
        assertTrue(route1.getRouteDirection().isWEST_IN());
        assertTrue(route2.getRouteDirection().isEAST_OUT());
    }

    @Test
    void routeCannotConnectToNonAdjacentRoute() {
        Route route1 = new Route(new Coordinate(5, 5), null);
        Route route2 = new Route(new Coordinate(5, 7), null);
        assertThrows(IllegalArgumentException.class, () -> route1.connectToPlaceable(route2));
    }

    @Test
    void routeSetsOutFlowWhenInDegreeIsThree() {
        Route route = new Route(new Coordinate(5, 5), null);
        Route route1 = new Route(new Coordinate(5, 4), null);
        Route route2 = new Route(new Coordinate(5, 6), null);
        Route route3 = new Route(new Coordinate(4, 5), null);
        route.connectToPlaceable(route1);
        route.connectToPlaceable(route2);
        route.connectToPlaceable(route3);
        assertEquals(3, route.getInDegree());
        assertEquals(1, route.getOutDegree());
    }

    @Test
    void routeHashCodeConsistency() {
        Route route1 = new Route(new Coordinate(5, 5), null);
        int initialHashCode = route1.hashCode();
        assertEquals(initialHashCode, route1.hashCode());
    }

    @Test
    void routeHashCodeEquality() {
        Route route1 = new Route(new Coordinate(5, 5), null);
        Route route2 = new Route(new Coordinate(5, 5), null);
        assertEquals(route1.hashCode(), route2.hashCode());
    }

    @Test
    void routeHashCodeInequality() {
        Route route1 = new Route(new Coordinate(5, 5), null);
        Route route2 = new Route(new Coordinate(5, 6), null);
        assertNotEquals(route1.hashCode(), route2.hashCode());
    }
}
package ece651.FactorySimulator.Board.Routes;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path.Routes.IPassable;
import ece651.FactorySimulator.Board.Path.Routes.Route;
import ece651.FactorySimulator.Board.Path.Routes.RouteFlow;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class RouteTest {
    @Test
    void testRouteInit() throws IOException {
        Route route = new Route();
        assertThrows(NullPointerException.class, () -> route.canBeConnected(new Coordinate(0, 1)));
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        IPassable route1 = new Route(new Coordinate(5, 4), simulationBoard);
        IPassable route2 = new Route(new Coordinate(5, 3), simulationBoard);
        route1.connectPrevious(route2);
        assertNull(simulationBoard.getPlaceableAt(route1.getCoordinate()));
        route1.addToBoard(simulationBoard);
        assertEquals(route1, simulationBoard.getPlaceableAt(route1.getCoordinate()));
    }

    @Test
    void testUpdateRouteFlow() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        IPassable route = new Route(new Coordinate(5, 4), null);
        simulationBoard.addPlaceable(route.getCoordinate(), route);
        assertEquals(0, route.getInDegree());
        assertEquals(0, route.getOutDegree());
        route.updateRouteFlow(simulationBoard);
        assertEquals(1, route.getInDegree());
        assertEquals(1, route.getOutDegree());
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
        route53.connectPrevious(route54);
        RouteFlow routeDirection53 = route53.getRouteDirection();
        assertTrue(routeDirection53.isEAST_IN());
        RouteFlow routeDirection54 = route54.getRouteDirection();
        assertTrue(routeDirection54.isWEST_OUT());
    }

    @Test
    void testNotStackable() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Route route54 = new Route(new Coordinate(5, 4), simulationBoard);
        Route route53 = new Route(new Coordinate(5, 3), simulationBoard);
        route53.connectPrevious(route54);
        assertFalse(() -> route54.canBeConnected(route53.getCoordinate()));
        assertTrue(() -> route53.canBeConnected(new Coordinate(5, 2)));
        assertFalse(route53.canBeConnected(new Coordinate(4, 4)));
        assertFalse(route54.canBeConnected(route54.getCoordinate()));
        Route route56 = new Route(new Coordinate(5, 6), simulationBoard);
        assertThrows(IllegalArgumentException.class, () -> route56.connectPrevious(route54));
    }

    @Test
    void testInvalidConnect() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Route route54 = new Route(new Coordinate(5, 4), simulationBoard);
        assertThrows(IllegalArgumentException.class, () -> route54.connectPrevious(route54));
        route54.addToBoard(simulationBoard);
        assertEquals(route54, simulationBoard.getPlaceableAt(route54.getCoordinate()));
    }

    @Test
    void testConnectionTowards() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        IPassable route55 = new Route(new Coordinate(5, 5), simulationBoard);
        IPassable route54 = new Route(new Coordinate(5, 4), simulationBoard);
        IPassable route56 = new Route(new Coordinate(5, 6), simulationBoard);
        IPassable route45 = new Route(new Coordinate(4, 5), simulationBoard);
        IPassable route65 = new Route(new Coordinate(6, 5), simulationBoard);
        IPassable route55Copy1 = route55.copyOf();
        assertDoesNotThrow(() -> route55Copy1.connectPrevious(route54.copyOf()));
        assertDoesNotThrow(() -> route55Copy1.connectPrevious(route56.copyOf()));
        assertDoesNotThrow(() -> route55Copy1.connectPrevious(route45.copyOf()));
        assertEquals(3, route55Copy1.getInDegree());
        assertEquals(1, route55Copy1.getOutDegree());
        assertFalse(route55Copy1.canBeConnected(route65.getCoordinate()));
        IPassable route55Copy2 = route55.copyOf();
        assertDoesNotThrow(() -> route55Copy2.connectPrevious(route45.copyOf()));
        assertDoesNotThrow(() -> route55Copy2.connectPrevious(route65.copyOf()));
        assertDoesNotThrow(() -> route55Copy2.connectPrevious(route54.copyOf()));
        assertEquals(3, route55Copy2.getInDegree());
        assertEquals(1, route55Copy2.getOutDegree());
        assertFalse(route55Copy2.canBeConnected(route56.getCoordinate()));
        IPassable route55Copy3 = route55.copyOf();
        assertDoesNotThrow(() -> route55Copy3.connectPrevious(route56.copyOf()));
        assertDoesNotThrow(() -> route55Copy3.connectPrevious(route65.copyOf()));
        assertDoesNotThrow(() -> route55Copy3.connectPrevious(route45.copyOf()));
        assertEquals(3, route55Copy3.getInDegree());
        assertEquals(1, route55Copy3.getOutDegree());
        assertFalse(route55Copy3.canBeConnected(route54.getCoordinate()));
        IPassable route55Copy4 = route55.copyOf();
        assertDoesNotThrow(() -> route55Copy4.connectPrevious(route54.copyOf()));
        assertDoesNotThrow(() -> route55Copy4.connectPrevious(route56.copyOf()));
        assertDoesNotThrow(() -> route55Copy4.connectPrevious(route65.copyOf()));
        assertEquals(3, route55Copy4.getInDegree());
        assertEquals(1, route55Copy4.getOutDegree());
        assertFalse(route55Copy4.canBeConnected(route45.getCoordinate()));
    }

    @Test
    void testCopyOf() {
        IPassable route1 = new Route(new Coordinate(5, 4), null);
        IPassable route2 = route1.copyOf();
        assertNotNull(route2);
        assertEquals(route1, route2);
    }

    @Test
    void routeCanBeConnectedAdjacentCoordinates() {
        Route route = new Route(new Coordinate(5, 5), null);
        assertTrue(route.canBeConnected(new Coordinate(5, 4))); // West
        assertTrue(route.canBeConnected(new Coordinate(5, 6))); // East
        assertTrue(route.canBeConnected(new Coordinate(4, 5))); // North
        assertTrue(route.canBeConnected(new Coordinate(6, 5))); // South
    }

    @Test
    void routeCannotFlowThroughNonAdjacentCoordinates() {
        Route route = new Route(new Coordinate(5, 5), null);
        assertFalse(route.canBeConnected(new Coordinate(5, 7)));
        assertFalse(route.canBeConnected(new Coordinate(7, 5)));
        assertFalse(route.canBeConnected(new Coordinate(4, 4)));
    }

    @Test
    void routeCannotFlowThroughItself() {
        Route route = new Route(new Coordinate(5, 5), null);
        assertFalse(route.canBeConnected(new Coordinate(5, 5)));
    }

    @Test
    void routeConnectsToAdjacentRoute() {
        Route route1 = new Route(new Coordinate(5, 5), null);
        Route route2 = new Route(new Coordinate(5, 4), null);
        route1.connectPrevious(route2);
        assertTrue(route1.getRouteDirection().isWEST_IN());
        assertTrue(route2.getRouteDirection().isEAST_OUT());
    }

    @Test
    void routeCannotConnectToNonAdjacentRoute() {
        Route route1 = new Route(new Coordinate(5, 5), null);
        Route route2 = new Route(new Coordinate(5, 7), null);
        assertThrows(IllegalArgumentException.class, () -> route1.connectPrevious(route2));
    }

    @Test
    void routeSetsOutFlowWhenInDegreeIsThree() {
        Route route = new Route(new Coordinate(5, 5), null);
        Route route1 = new Route(new Coordinate(5, 4), null);
        Route route2 = new Route(new Coordinate(5, 6), null);
        Route route3 = new Route(new Coordinate(4, 5), null);
        route.connectPrevious(route1);
        route.connectPrevious(route2);
        route.connectPrevious(route3);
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

    @Test
    void connectPreviousConflictingDirection() {
        Route route33 = new Route(new Coordinate(3, 3), null);
        Route route23 = new Route(new Coordinate(2, 3), null);
        Route route43 = new Route(new Coordinate(4, 3), null);
        Route route32 = new Route(new Coordinate(3, 2), null);
        Route route34 = new Route(new Coordinate(3, 4), null);
        RouteFlow outFlow = new RouteFlow();
        outFlow.setEAST_OUT(true);
        outFlow.setSOUTH_OUT(true);
        outFlow.setWEST_OUT(true);
        outFlow.setNORTH_OUT(true);
        route33.setRouteDirection(outFlow);
        assertThrows(IllegalArgumentException.class, () -> route33.connectPrevious(route23));
        assertThrows(IllegalArgumentException.class, () -> route33.connectPrevious(route43));
        assertThrows(IllegalArgumentException.class, () -> route33.connectPrevious(route32));
        assertThrows(IllegalArgumentException.class, () -> route33.connectPrevious(route34));
    }
}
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
        assertThrows(NullPointerException.class, () -> route.isStackable(new Coordinate(0, 1)));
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
        route53.connectRoute(route54);
        RouteFlow routeDirection53 = route53.getRouteDirection();
        assertTrue(routeDirection53.isEAST_IN());
        RouteFlow routeDirection54 = route54.getRouteDirection();
        assertTrue(routeDirection54.isWEST_OUT());
        IPlaceable building = new Building();
        building.isStackable(new Coordinate(0 ,0));
    }

    @Test
    void testNotStackable() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Route route54 = new Route(new Coordinate(5, 4), simulationBoard);
        Route route53 = new Route(new Coordinate(5, 3), simulationBoard);
        route53.connectRoute(route54);
        assertFalse(() -> route54.isStackable(route53.getCoordinate()));
        assertTrue(() -> route53.isStackable(new Coordinate(5, 2)));
        assertThrows(IllegalArgumentException.class, () -> route53.isStackable(new Coordinate(4, 4)));
        assertThrows(IllegalArgumentException.class, () -> route54.isStackable(route54.getCoordinate()));
        Route route56 = new Route(new Coordinate(5, 6), simulationBoard);
        assertThrows(IllegalArgumentException.class, () -> route56.connectRoute(route54));
    }

    @Test
    void testInvalidConnect() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Route route54 = new Route(new Coordinate(5, 4), simulationBoard);
        assertThrows(IllegalArgumentException.class, () -> route54.connectRoute(route54));
        route54.addToBoard(simulationBoard);
        assertEquals(route54, simulationBoard.getPlaceableAt(route54.getCoordinate()));
    }

    @Test
    void testConnectionTowards() throws IOException {
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors2, new EventQueue());
        SimulationBoard simulationBoard = data.getSimulationBoard();
        Route route55 = new Route(new Coordinate(5, 5), simulationBoard);
        Route route54 = new Route(new Coordinate(5, 4), simulationBoard);
        Route route56 = new Route(new Coordinate(5, 6), simulationBoard);
        Route route45 = new Route(new Coordinate(4, 5), simulationBoard);
        Route route65 = new Route(new Coordinate(6, 5), simulationBoard);
        assertDoesNotThrow(() -> route55.connectRoute(route54));
        assertDoesNotThrow(() -> route55.connectRoute(route56));
        assertDoesNotThrow(() -> route55.connectRoute(route45));
        assertEquals(3, route55.getInDegree());
        assertEquals(1, route55.getOutDegree());
        assertFalse(route55.isStackable(route65.getCoordinate()));
    }
}
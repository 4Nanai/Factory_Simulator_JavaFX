package ece651.FactorySimulator.Board.Routes;

import ece651.FactorySimulator.Board.Path.Routes.RouteFlow;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RouteFlowTest {
    @Test
    void routeFlowInitialState() {
        RouteFlow routeFlow = new RouteFlow();
        assertFalse(routeFlow.isNORTH_IN());
        assertFalse(routeFlow.isNORTH_OUT());
        assertFalse(routeFlow.isSOUTH_IN());
        assertFalse(routeFlow.isSOUTH_OUT());
        assertFalse(routeFlow.isEAST_IN());
        assertFalse(routeFlow.isEAST_OUT());
        assertFalse(routeFlow.isWEST_IN());
        assertFalse(routeFlow.isWEST_OUT());
    }

    @Test
    void routeFlowSettersAndGetters() {
        RouteFlow routeFlow = new RouteFlow();
        routeFlow.setNORTH_IN(true);
        assertTrue(routeFlow.isNORTH_IN());
        routeFlow.setNORTH_OUT(true);
        assertTrue(routeFlow.isNORTH_OUT());
        routeFlow.setSOUTH_IN(true);
        assertTrue(routeFlow.isSOUTH_IN());
        routeFlow.setSOUTH_OUT(true);
        assertTrue(routeFlow.isSOUTH_OUT());
        routeFlow.setEAST_IN(true);
        assertTrue(routeFlow.isEAST_IN());
        routeFlow.setEAST_OUT(true);
        assertTrue(routeFlow.isEAST_OUT());
        routeFlow.setWEST_IN(true);
        assertTrue(routeFlow.isWEST_IN());
        routeFlow.setWEST_OUT(true);
        assertTrue(routeFlow.isWEST_OUT());
    }

    @Test
    void routeFlowEquality() {
        RouteFlow routeFlow1 = new RouteFlow();
        RouteFlow routeFlow2 = new RouteFlow();
        assertEquals(routeFlow1, routeFlow2);
        routeFlow1.setNORTH_IN(true);
        assertNotEquals(routeFlow1, routeFlow2);
        routeFlow2.setNORTH_IN(true);
        assertEquals(routeFlow1, routeFlow2);
    }

    @Test
    void routeFlowHashCode() {
        RouteFlow routeFlow1 = new RouteFlow();
        RouteFlow routeFlow2 = new RouteFlow();
        assertEquals(routeFlow1.hashCode(), routeFlow2.hashCode());
        routeFlow1.setNORTH_IN(true);
        assertNotEquals(routeFlow1.hashCode(), routeFlow2.hashCode());
        routeFlow2.setNORTH_IN(true);
        assertEquals(routeFlow1.hashCode(), routeFlow2.hashCode());
    }
}
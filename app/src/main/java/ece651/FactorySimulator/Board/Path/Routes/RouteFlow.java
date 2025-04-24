package ece651.FactorySimulator.Board.Path.Routes;

import java.util.Objects;

public class RouteFlow {
    private boolean NORTH_IN;
    private boolean NORTH_OUT;
    private boolean SOUTH_IN;
    private boolean SOUTH_OUT;
    private boolean EAST_IN;
    private boolean EAST_OUT;
    private boolean WEST_IN;
    private boolean WEST_OUT;

    public RouteFlow() {
        this.NORTH_IN = false;
        this.NORTH_OUT = false;
        this.SOUTH_IN = false;
        this.SOUTH_OUT = false;
        this.EAST_IN = false;
        this.EAST_OUT = false;
        this.WEST_IN = false;
        this.WEST_OUT = false;
    }

    public boolean isNORTH_IN() {
        return NORTH_IN;
    }

    public void setNORTH_IN(boolean NORTH_IN) {
        this.NORTH_IN = NORTH_IN;
    }

    public boolean isNORTH_OUT() {
        return NORTH_OUT;
    }

    public void setNORTH_OUT(boolean NORTH_OUT) {
        this.NORTH_OUT = NORTH_OUT;
    }

    public boolean isSOUTH_IN() {
        return SOUTH_IN;
    }

    public void setSOUTH_IN(boolean SOUTH_IN) {
        this.SOUTH_IN = SOUTH_IN;
    }

    public boolean isSOUTH_OUT() {
        return SOUTH_OUT;
    }

    public void setSOUTH_OUT(boolean SOUTH_OUT) {
        this.SOUTH_OUT = SOUTH_OUT;
    }

    public boolean isEAST_IN() {
        return EAST_IN;
    }

    public void setEAST_IN(boolean EAST_IN) {
        this.EAST_IN = EAST_IN;
    }

    public boolean isEAST_OUT() {
        return EAST_OUT;
    }

    public void setEAST_OUT(boolean EAST_OUT) {
        this.EAST_OUT = EAST_OUT;
    }

    public boolean isWEST_IN() {
        return WEST_IN;
    }

    public void setWEST_IN(boolean WEST_IN) {
        this.WEST_IN = WEST_IN;
    }

    public boolean isWEST_OUT() {
        return WEST_OUT;
    }

    public void setWEST_OUT(boolean WEST_OUT) {
        this.WEST_OUT = WEST_OUT;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RouteFlow routeFlow = (RouteFlow) o;
        return NORTH_IN == routeFlow.NORTH_IN && NORTH_OUT == routeFlow.NORTH_OUT && SOUTH_IN == routeFlow.SOUTH_IN && SOUTH_OUT == routeFlow.SOUTH_OUT && EAST_IN == routeFlow.EAST_IN && EAST_OUT == routeFlow.EAST_OUT && WEST_IN == routeFlow.WEST_IN && WEST_OUT == routeFlow.WEST_OUT;
    }

    @Override
    public int hashCode() {
        return Objects.hash(NORTH_IN, NORTH_OUT, SOUTH_IN, SOUTH_OUT, EAST_IN, EAST_OUT, WEST_IN, WEST_OUT);
    }
}
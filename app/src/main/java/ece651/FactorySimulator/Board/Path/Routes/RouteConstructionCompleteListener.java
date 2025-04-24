package ece651.FactorySimulator.Board.Path.Routes;

public interface RouteConstructionCompleteListener {
    /**
     * This method is called when the route construction is complete.
     *
     * @param route the constructed route
     */
    void onRouteConstructionComplete(Route route);
}

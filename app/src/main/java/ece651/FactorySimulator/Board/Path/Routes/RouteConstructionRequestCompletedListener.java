package ece651.FactorySimulator.Board.Path.Routes;

import ece651.FactorySimulator.Requests.RouteConstructionRequest;

public interface RouteConstructionRequestCompletedListener {
    /**
     * This method is called when the route construction request is completed.
     * @param request the completed route construction request
     */
    void onRouteConstructionRequestCompleted(RouteConstructionRequest request);
}

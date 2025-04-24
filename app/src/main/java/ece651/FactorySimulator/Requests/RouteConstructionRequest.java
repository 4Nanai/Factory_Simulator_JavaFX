package ece651.FactorySimulator.Requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.FactorySimulationData;

public class RouteConstructionRequest extends Request {
    @JsonProperty("route_construction")
    private boolean isRouteConstruction = true;

    public RouteConstructionRequest() {
        super();
    }

    public RouteConstructionRequest(String recipe,
                                    String uuid,
                                    String target,
                                    int latency,
                                    FactorySimulationData data) {
        super(recipe, uuid, target, latency, data);
    }
}

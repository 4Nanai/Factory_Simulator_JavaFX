package ece651.FactorySimulator.Requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.FactorySimulationData;

public class BuildingConstructionRequest extends Request {
    @JsonProperty("construction")
    private boolean isConstruction = true;

    public BuildingConstructionRequest() {}

    public BuildingConstructionRequest(String recipe, String source, String target, int latency, FactorySimulationData data) {
        super(recipe, source, target, latency, data);
    }
}

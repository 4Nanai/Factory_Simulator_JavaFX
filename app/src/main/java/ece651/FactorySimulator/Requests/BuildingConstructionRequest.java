package ece651.FactorySimulator.Requests;

import ece651.FactorySimulator.FactorySimulationData;

public class BuildingConstructionRequest extends Request {
    public BuildingConstructionRequest(String recipe, String source, String target, int latency, FactorySimulationData data) {
        super(recipe, source, target, latency, data);
    }
}

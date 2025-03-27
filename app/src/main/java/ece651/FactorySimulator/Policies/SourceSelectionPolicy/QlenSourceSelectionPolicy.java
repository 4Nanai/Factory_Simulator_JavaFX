package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.Core.SourceSelectionResultEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This class implements the QLEN (Queue Length) source selection policy.
 * It selects the source building with the shortest queue length to be used for processing.
 */
public class QlenSourceSelectionPolicy implements ISourceSelectionPolicy{
    @JsonProperty("policy_name")
    private String policyName = "qlen";

    @Override
    public String getPolicyName() {
        return policyName;
    }


    @Override
    public Building applySourcePolicy(Building thisBuilding, List<Building> sources, SourceSelectionResultEvent event) {
        // Find the source with the fewest requests in its queue
        int minQueueSize = Integer.MAX_VALUE;
        // Create a map to store the scores of each source building
        Map<String, Integer> factoryScores = new HashMap<>();
        Building selectedSource = null;
        for (Building source : sources) {
            if (source.getWaitingQueueSize() < minQueueSize) {
                minQueueSize = source.getWaitingQueueSize();
                factoryScores.put(source.getName(), source.getWaitingQueueSize());
                selectedSource = source;
            }
        }
        if (selectedSource == null) {
            throw new IllegalArgumentException("No source found for ingredient: " + event.getIngredientName());
        }
        event.setFactoryScores(factoryScores);
        return selectedSource;
    }
}

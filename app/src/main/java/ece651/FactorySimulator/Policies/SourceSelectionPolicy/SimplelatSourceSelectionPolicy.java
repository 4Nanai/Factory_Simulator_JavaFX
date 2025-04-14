package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.Core.SourceSelectionResultEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This class implements the Simple Latency (Simplelat) source selection policy.
 * It selects the source building with the current working request remained latency to be used for processing.
 */
public class SimplelatSourceSelectionPolicy implements ISourceSelectionPolicy {
    public static final String NAME = "simplelat";

    @JsonProperty("policy_name")
    private String policyName = NAME;

    @Override
    public String getPolicyName() {
        return policyName;
    }

    @Override
    public Building applySourcePolicy(Building thisBuilding, List<Building> sources, SourceSelectionResultEvent event) {
        Building selectedBuilding = null;
        int minTotalLatency = Integer.MAX_VALUE;

        // Create a map to store the scores of each source building
        Map<String, Integer> factoryScores = new HashMap<>();

        for (Building source : sources) {
            int totalLatency = source.calculateTotalLatency();

            // Update factory scores
            factoryScores.put(source.getName(), totalLatency);

            // Select the source with the smallest total latency
            if (totalLatency < minTotalLatency) {
                minTotalLatency = totalLatency;
                selectedBuilding = source;
            }
        }

        event.setFactoryScores(factoryScores);
        return selectedBuilding;
    }
}


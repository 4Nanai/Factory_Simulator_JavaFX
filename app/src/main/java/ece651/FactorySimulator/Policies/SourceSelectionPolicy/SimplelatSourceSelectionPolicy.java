package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.Core.SourceSelectionResultEvent;

import java.util.List;

/**
 * This class implements the Simple Latency (Simplelat) source selection policy.
 * It selects the source building with the current working request remained latency to be used for processing.
 */
public class SimplelatSourceSelectionPolicy implements ISourceSelectionPolicy {
    @JsonProperty("policy_name")
    private String policyName = "simplelat";

    @Override
    public String getPolicyName() {
        return policyName;
    }

    @Override
    public Building applySourcePolicy(Building thisBuilding, List<Building> sources, SourceSelectionResultEvent event) {
        return null;
    }
}

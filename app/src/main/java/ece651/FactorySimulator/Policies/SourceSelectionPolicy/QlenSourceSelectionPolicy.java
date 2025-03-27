package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.Core.SourceSelectionResultEvent;

import java.util.List;

/**
 * This class implements the QLEN (Queue Length) source selection policy.
 * It selects the source building with the shortest queue length to be used for processing.
 */
public class QlenSourceSelectionPolicy implements ISourceSelectionPolicy{
    @JsonProperty("policy_name")
    private String policyName = "qlen";

    public String getPolicyName() {
        return policyName;
    }


    @Override
    public Building applySourcePolicy(Building thisBuilding, List<Building> sources, SourceSelectionResultEvent event) {
        return null;
    }
}

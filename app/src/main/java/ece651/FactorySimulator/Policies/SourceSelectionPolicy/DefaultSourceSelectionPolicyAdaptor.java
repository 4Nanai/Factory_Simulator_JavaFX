package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.Core.SourceSelectionResultEvent;

import java.util.List;

/**
 * This class is the default source selection policy.
 * It contains a default policy that is used when no other policy is specified.
 */
public class DefaultSourceSelectionPolicyAdaptor implements ISourceSelectionPolicy {
    @JsonProperty("actual_policy")
    private ISourceSelectionPolicy actualPolicy;

    public DefaultSourceSelectionPolicyAdaptor() {
    }

    public ISourceSelectionPolicy getActualPolicy() {
        return actualPolicy;
    }

    public void setActualPolicy(ISourceSelectionPolicy actualPolicy) {
        this.actualPolicy = actualPolicy;
    }

    @JsonIgnore
    @Override
    public String getPolicyName() {
        return this.actualPolicy.getPolicyName();
    }

    @Override
    public Building applySourcePolicy(Building thisBuilding, List<Building> sources, SourceSelectionResultEvent event) {
        return this.actualPolicy.applySourcePolicy(thisBuilding, sources, event);
    }
}

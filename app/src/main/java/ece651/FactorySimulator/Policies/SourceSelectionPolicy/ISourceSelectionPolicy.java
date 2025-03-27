package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.Core.SourceSelectionResultEvent;

import java.util.List;

/**
 * This interface defines the source selection policy for buildings.
 * It is used to determine which source building to use for a building.
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = QlenSourceSelectionPolicy.class, name = "QLEN"),
        @JsonSubTypes.Type(value = RecursivelatSourceSelectionPolicy.class, name = "RECURSIVELAT"),
        @JsonSubTypes.Type(value = SimplelatSourceSelectionPolicy.class, name = "SIMPLELAT"),
        @JsonSubTypes.Type(value = DefaultSourceSelectionPolicyAdaptor.class, name = "DEFAULT")
})
public interface ISourceSelectionPolicy {
    String getPolicyName();
    Building applySourcePolicy(Building thisBuilding, List<Building> sources, SourceSelectionResultEvent event);
}

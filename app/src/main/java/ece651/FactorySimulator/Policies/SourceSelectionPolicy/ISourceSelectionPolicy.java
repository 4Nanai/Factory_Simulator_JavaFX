package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import ece651.FactorySimulator.Buildings.Building;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = QlenSourceSelectionPolicy.class, name = "QLEN"),
        @JsonSubTypes.Type(value = RecursivelatSourceSelectionPolicy.class, name = "RECURSIVELAT"),
        @JsonSubTypes.Type(value = SimplelatSourceSelectionPolicy.class, name = "SIMPLELAT"),
        @JsonSubTypes.Type(value = DefaultSourceSelectionPolicy.class, name = "DEFAULT")
})
public interface ISourceSelectionPolicy {
    Building applySourcePolicy(Building thisBuilding);
}

package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import ece651.FactorySimulator.Buildings.Building;

public interface ISourceSelectionPolicy {
    Building applySourcePolicy(Building thisBuilding);
}

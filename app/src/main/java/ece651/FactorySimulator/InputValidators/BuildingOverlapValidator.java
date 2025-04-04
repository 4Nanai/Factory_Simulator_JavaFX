package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.HashMap;
import java.util.Map;

/**
 * Validator to check if there are no two buildings with coordinate information are the same
 * Buildings without coordinate information are ignored
 */
public class BuildingOverlapValidator extends InputValidator {
    public BuildingOverlapValidator(InputValidator next) {
        super(next);
    }

    @Override
    protected String checkMyRule(FactorySimulationData data) {
        Map<Long, Building> occupied = new HashMap<>();
        for (Building b : data.getBuildings()) {
            if(b.getRow() != null && b.getColumn() != null) {
                long key = (long) b.getRow() << 32 | b.getColumn();
                if (occupied.containsKey(key)) {
                    return "Building " + b.getName() + " overlaps with building " + occupied.get(key).getName()
                            + " at (" + b.getRow() + ", " + b.getColumn() + ")";
                } else {
                    occupied.put(key, b);
                }
            }
        }
        return null;
    }
}

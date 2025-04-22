package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Buildings.BuildingType;
import ece651.FactorySimulator.Buildings.Factory;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.Map;

/**
 * Validator that ensures each factory building has a defined type in the simulation data.
 * <p>
 * This validator checks that every building that is designated as a factory (i.e. has a non-null type)
 * references a type that is present in the simulation's type map.
 * </p>
 * <p>
 * If a factory's type is not defined in the simulation data, the validator returns an error message
 * specifying the undefined type and the building's name. Otherwise, it returns {@code null}, indicating
 * that the building's type is valid.
 * </p>
 *
 * @see InputValidator
 * @see FactorySimulationData
 * @see Building
 * @see BuildingType
 */
public class BuildingTypeValidator extends InputValidator {

    /**
     * Constructs a new BuildingTypeValidator with the specified next validator in the chain.
     *
     * @param next the next {@code InputValidator} in the chain; may be {@code null} if this is the last validator.
     */
    public BuildingTypeValidator(InputValidator next) {
        super(next);
    }

    /**
     * Checks that every factory building in the provided simulation data has a type defined in the type map.
     * <p>
     * For each building that is a factory (determined by {@link Building#isFactory()}), the method verifies
     * that the type (obtained via {@link Factory#getTypeName()}) exists in the simulation data's type map.
     * If a building references an undefined type, an error message is returned indicating which building and type
     * caused the error.
     * </p>
     *
     * @param data the factory simulation data containing buildings and types.
     * @return an error message if a factory's type is not defined; {@code null} if all factory buildings have defined types.
     */
    @Override
    protected String checkMyRule(FactorySimulationData data) {
        Map<String, BuildingType> typeMap = data.getTypeMap();
        for (Building building : data.getBuildings()) {
            if (building instanceof Factory factory && !typeMap.containsKey(factory.getTypeName())) {
                return "Error: The type " + factory.getTypeName() +
                        " of building " + building.getName() +
                        " is not defined";
            }
        }
        return null;
    }
}
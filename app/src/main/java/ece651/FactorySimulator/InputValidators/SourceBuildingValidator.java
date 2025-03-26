package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;

/**
 * Validator that ensures all source building references in every building are defined
 * in the simulation data.
 * <p>
 * This validator iterates over every building in the simulation data and checks that each source
 * building name listed in a building's sources (obtained via {@link Building#getSourcesName()})
 * exists in the simulation's building map (obtained via {@link FactorySimulationData#getBuildingMap()}).
 * If a source building name is not found, an error message is returned indicating the undefined source.
 * </p>
 * <p>
 * If all source building references are valid, the validator returns {@code null}.
 * </p>
 *
 * @see InputValidator
 * @see FactorySimulationData
 * @see Building
 */
public class SourceBuildingValidator extends InputValidator {

    /**
     * Constructs a new {@code SourceBuildingValidator} with the specified next validator in the chain.
     *
     * @param next the next {@code InputValidator} in the chain; may be {@code null} if this is the last validator.
     */
    public SourceBuildingValidator(InputValidator next) {
        super(next);
    }

    /**
     * Checks that every source building referenced in each building's sources list is defined
     * in the simulation data.
     * <p>
     * The method iterates over each building in the provided simulation data. For every building,
     * it iterates over its list of source names. If any source name is not present in the simulation's
     * building map, the validator returns an error message specifying the undefined source.
     * Otherwise, if all sources are valid, the method returns {@code null}.
     * </p>
     *
     * @param data the factory simulation data containing the buildings and the building map.
     * @return an error message if a referenced source building is not defined; {@code null} otherwise.
     */
    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Building building : data.getBuildings()) {
            for (String source : building.getSourcesName()) {
                if (!data.getBuildingMap().containsKey(source)) {
                    return "Error: The source " + source + " is not defined in the buildings section";
                }
            }
        }
        return null;
    }
}
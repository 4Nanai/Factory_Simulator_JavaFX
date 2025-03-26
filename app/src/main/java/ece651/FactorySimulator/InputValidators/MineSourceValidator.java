package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;

/**
 * Validator that ensures mines do not have any source buildings.
 * <p>
 * In this simulation, mines are designated for extracting raw resources and therefore should not list any source buildings.
 * This validator iterates over every building in the simulation data. For each building identified as a mine (using {@link Building#isMine()}),
 * it checks that its sources list (obtained via {@link Building#getSourcesName()}) is empty.
 * If a mine has one or more sources, the validator returns an error message indicating the mine's name and its source list.
 * </p>
 *
 * @see InputValidator
 * @see FactorySimulationData
 * @see Building
 */
public class MineSourceValidator extends InputValidator {

    /**
     * Constructs a new {@code MineSourceValidator} with the specified next validator in the chain.
     *
     * @param next the next {@code InputValidator} in the chain; may be {@code null} if this is the last validator.
     */
    public MineSourceValidator(InputValidator next) {
        super(next);
    }

    /**
     * Checks that every mine in the simulation data does not have any source buildings.
     * <p>
     * The method iterates through all buildings provided in the simulation data. For each building,
     * if the building is identified as a mine (via {@link Building#isMine()}) and its sources list (via {@link Building#getSourcesName()})
     * is not empty, the validator returns an error message specifying that the mine should not have any sources along with the list of sources.
     * If all mines have an empty sources list, the method returns {@code null} to indicate that the rule is satisfied.
     * </p>
     *
     * @param data the factory simulation data containing the buildings.
     * @return an error message if any mine has one or more source buildings; {@code null} if all mines have no sources.
     */
    @Override
    protected String checkMyRule(FactorySimulationData data) {
        for (Building building : data.getBuildings()) {
            if (building.isMine() && !building.getSourcesName().isEmpty()) {
                return "Error: The mine " + building.getName() +
                        " is not supposed to have any source, but it has: " +
                        building.getSourcesName().toString();
            }
        }
        return null;
    }
}
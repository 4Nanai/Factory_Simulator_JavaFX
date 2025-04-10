package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;

/**
 * An abstract base class for input validators in the factory simulation.
 * <p>
 * Implementations of this class encapsulate a single validation rule on a
 * {@link FactorySimulationData} object. Validators can be chained together
 * in a chain-of-responsibility pattern. When {@code validateInput} is invoked,
 * the current validator's rule is checked, and if no error message is returned,
 * the next validator in the chain (if any) is invoked.
 * <p>
 * Each concrete validator must implement the {@link #checkMyRule(FactorySimulationData)}
 * method, which returns an error message as a {@code String} if the validation rule fails,
 * or {@code null} if the rule passes.
 * <p>
 * The {@link #validateInput(FactorySimulationData)} method calls {@code checkMyRule}
 * on the current validator and, if that returns {@code null}, delegates to the next
 * validator in the chain. If no validator returns an error message, {@code validateInput}
 * returns {@code null}.
 * <p>
 * --------------------------------------------------------------------------
 * Suggested Validator Build Sequence:
 * --------------------------------------------------------------------------
 * 1. UniqueNameValidator
 *    - Must run before map construction to ensure all names are unique.
 * 2. CharacterValidator
 *    - Checks that building, type, and recipe names do not contain invalid character '.
 * 3. BuildingTypeValidator
 *    - Ensures that every building’s type is defined in the types section.
 * 4. SourceBuildingValidator
 *    - Verifies that all buildings referenced as sources in a building are defined
 *      in the buildings section.
 * 5. MineSourceValidator
 *    - Validates that a mine does not have any sources (i.e., the sources field is either
 *      missing or an empty array).
 * 6. TypeRecipeValidator
 *    - Ensures that every recipe mentioned in the types section is defined in the recipes section.
 * 7. RecipeIngredientValidator
 *    - Checks that all ingredients specified in the recipes are defined in the recipes section.
 * 8. FactoryRecipeValidator
 *    - Verifies that recipes used by factories are appropriate – each recipe must have at least one input ingredient.
 * 9. MineRecipeValidator
 *    - Ensures that recipes used by mines have no ingredients (i.e., the ingredients list is empty).
 * 10. FactoryIngredientAvailabilityValidator
 *     - Confirms that for each factory, every ingredient required by its recipes is available from at least one of its source buildings.
 * 11. RecipeLatencyValidator
 *     - Validates the latency settings for recipes (ensuring they meet expected performance or process constraints).
 * <p>
 * --------------------------------------------------------------------------
 * Validators Available:
 * - UniqueNameValidator
 * - CharacterValidator
 * - BuildingTypeValidator
 * - SourceBuildingValidator
 * - MineSourceValidator
 * - TypeRecipeValidator
 * - RecipeIngredientValidator
 * - FactoryRecipeValidator
 * - MineRecipeValidator
 * - FactoryIngredientAvailabilityValidator
 * - RecipeLatencyValidator
 */
public abstract class InputValidator {
    private final InputValidator next;

    /**
     * Constructs an {@code InputValidator} with the specified next validator in the chain.
     *
     * @param next the next validator in the chain; may be {@code null} if this is the last validator.
     */
    public InputValidator(InputValidator next) {
        this.next = next;
    }

    /**
     * Checks the specific validation rule implemented by this validator.
     *
     * @param data the factory simulation data to validate.
     * @return an error message if the validation fails; {@code null} if the validation passes.
     */
    protected abstract String checkMyRule(FactorySimulationData data);

    /**
     * Validates the input data by executing this validator's rule and then delegating
     * to the next validator in the chain if no error was found.
     *
     * @param data the factory simulation data to validate.
     * @return the first encountered error message, or {@code null} if no errors are found.
     */
    public String validateInput(FactorySimulationData data) {
        String msg = checkMyRule(data);
        if (msg != null) {
            return msg;
        }
        if (next != null) {
            return next.validateInput(data);
        }
        return null;
    }

    public static InputValidator buildChain() {
        InputValidator chain = new RecipeLatencyValidator(null);
        chain = new FactoryIngredientAvailabilityValidator(chain);
        chain = new RecipeIngredientCircularDependencyValidator(chain);
        chain = new MineRecipeValidator(chain);
        chain = new FactoryRecipeValidator(chain);
        chain = new RecipeIngredientValidator(chain);
        chain = new TypeRecipeValidator(chain);
        chain = new MineSourceValidator(chain);
        chain = new SourceBuildingValidator(chain);
        chain = new BuildingTypeValidator(chain);
        chain = new BuildingCoordinateIntegrityValidator(chain);
        chain = new CharacterValidator(chain);
        chain = new UniqueNameValidator(chain);
        chain = new StorageCapacityValidator(chain);
        chain = new StoragePriorityValidator(chain);
        chain = new StorageRecipeMustDefineValidator(chain);
        return chain;
    }
}
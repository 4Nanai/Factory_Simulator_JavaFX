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
 * </p>
 *
 * <p>
 * Each concrete validator must implement the {@link #checkMyRule(FactorySimulationData)}
 * method, which returns an error message as a {@code String} if the validation rule fails,
 * or {@code null} if the rule passes.
 * </p>
 *
 * <p>
 * The {@link #validateInput(FactorySimulationData)} method calls {@code checkMyRule}
 * on the current validator and, if that returns {@code null}, delegates to the next validator in the chain.
 * If no validator returns an error message, {@code validateInput} returns {@code null}.
 * </p>
 *
 * @see FactorySimulationData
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
}
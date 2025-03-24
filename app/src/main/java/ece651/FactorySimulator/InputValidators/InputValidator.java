package ece651.FactorySimulator.InputValidators;

import ece651.FactorySimulator.FactorySimulationData;

public abstract class InputValidator {
    private final InputValidator next;

    public InputValidator(InputValidator next) {
        this.next = next;
    }

    protected abstract String checkMyRule(FactorySimulationData data);

    public String validateInput(FactorySimulationData data) {
        if (checkMyRule(data) != null) {
            return checkMyRule(data);
        }
        if (next != null) {
            return next.checkMyRule(data);
        }
        return null;
    }
}

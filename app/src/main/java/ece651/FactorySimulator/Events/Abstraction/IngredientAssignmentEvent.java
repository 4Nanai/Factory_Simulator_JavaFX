package ece651.FactorySimulator.Events.Abstraction;

import ece651.FactorySimulator.Events.IVerbosityLimited;

public abstract class IngredientAssignmentEvent<T> extends EventBase<T> implements IVerbosityLimited {
    private final String recipe;
    private final String sourceBuilding;
    private final String targetBuilding;

    public String getRecipe() {
        return recipe;
    }

    public String getSourceBuilding() {
        return sourceBuilding;
    }

    public String getTargetBuilding() {
        return targetBuilding;
    }

    public IngredientAssignmentEvent(String recipe, String sourceBuilding, String targetBuilding) {
        this.recipe = recipe;
        this.sourceBuilding = sourceBuilding;
        this.targetBuilding = targetBuilding;
    }

    @Override
    public int getVerbosity() {
        return 1;
    }
}

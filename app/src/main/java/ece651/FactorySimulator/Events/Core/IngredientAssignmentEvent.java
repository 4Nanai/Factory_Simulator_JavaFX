package ece651.FactorySimulator.Events.Core;

import ece651.FactorySimulator.Events.IEventVisitor;
import ece651.FactorySimulator.Events.IVerbosityLimited;

public class IngredientAssignmentEvent extends EventBase implements IVerbosityLimited {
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

//    @Override
//    public String toString() {
//        return "IngredientAssignmentEvent{" +
//                "recipe='" + recipe + '\'' +
//                ", sourceBuilding='" + sourceBuilding + '\'' +
//                ", targetBuilding='" + targetBuilding + '\'' +
//                '}';
//    }

    @Override
    public void accept (IEventVisitor visitor) {
        visitor.visit(this);
    }
}

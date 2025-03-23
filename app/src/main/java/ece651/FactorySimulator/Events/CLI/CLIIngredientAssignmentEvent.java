package ece651.FactorySimulator.Events.CLI;

import ece651.FactorySimulator.Events.Abstraction.IngredientAssignmentEvent;

public class CLIIngredientAssignmentEvent extends IngredientAssignmentEvent<String> {
    public CLIIngredientAssignmentEvent(String recipe, String sourceBuilding, String targetBuilding) {
        super(recipe, sourceBuilding, targetBuilding);
    }

    @Override
    public String getRepresentation() {
        return "[ingredient assignment]: " + this.getRecipe() + " assigned to " + this.getSourceBuilding() + " to deliver to " + this.getTargetBuilding();
    }
}

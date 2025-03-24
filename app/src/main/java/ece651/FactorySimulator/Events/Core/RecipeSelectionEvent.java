package ece651.FactorySimulator.Events.Core;

import ece651.FactorySimulator.Events.IEventVisitor;
import ece651.FactorySimulator.Events.IVerbosityLimited;
import ece651.FactorySimulator.Requests.Request;

import java.util.Map;

public class RecipeSelectionEvent extends EventBase implements IVerbosityLimited {
    private final String factoryName;
    private final String policyName;
    private final int timestamp;
    private final Map<Integer, Request> recipeStatus;
    private final int selectedRecipe;

    public String getFactoryName() {
        return factoryName;
    }

    public String getPolicyName() {
        return policyName;
    }

    public int getTimestamp() {
        return timestamp;
    }

    public Map<Integer, Request> getRecipeStatus() {
        return recipeStatus;
    }

    public int getSelectedRecipe() {
        return selectedRecipe;
    }

    public RecipeSelectionEvent(String factoryName, String policyName, int timestamp, Map<Integer, Request> recipeStatus, int selectedRecipe) {
        this.factoryName = factoryName;
        this.policyName = policyName;
        this.timestamp = timestamp;
        this.recipeStatus = recipeStatus;
        this.selectedRecipe = selectedRecipe;
    }

    @Override
    public int getVerbosity() {
        return 2;
    }

    @Override
    public void accept (IEventVisitor visitor) {
        visitor.visit(this);
    }
}

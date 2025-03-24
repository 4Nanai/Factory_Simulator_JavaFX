package ece651.FactorySimulator.Events.Core;

import ece651.FactorySimulator.Events.IEventVisitor;
import ece651.FactorySimulator.Events.IVerbosityLimited;

import java.util.Map;

public class SourceSelectionResultEvent extends EventBase implements IVerbosityLimited {
    private final String buildingName;
    private final String recipeName;
    private final int ingredientIndex;
    private final String ingredientName;
    private final Map<String, Integer> factoryScores;
    private final String selectedFactoryName;

    public String getBuildingName() {
        return buildingName;
    }

    public String getRecipeName() {
        return recipeName;
    }

    public int getIngredientIndex() {
        return ingredientIndex;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public Map<String, Integer> getFactoryScores() {
        return factoryScores;
    }

    public String getSelectedFactoryName() {
        return selectedFactoryName;
    }

    public SourceSelectionResultEvent(String buildingName, String recipeName, int ingredientIndex, String ingredientName, Map<String, Integer> factoryScores, String selectedFactoryName) {
        this.buildingName = buildingName;
        this.recipeName = recipeName;
        this.ingredientIndex = ingredientIndex;
        this.ingredientName = ingredientName;
        this.factoryScores = factoryScores;
        this.selectedFactoryName = selectedFactoryName;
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

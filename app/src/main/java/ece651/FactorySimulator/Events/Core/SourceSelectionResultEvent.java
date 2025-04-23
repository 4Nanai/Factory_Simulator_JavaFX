package ece651.FactorySimulator.Events.Core;

import ece651.FactorySimulator.Events.IEventVisitor;
import ece651.FactorySimulator.Events.IVerbosityLimited;

import java.util.Map;
import java.util.Objects;

public class SourceSelectionResultEvent extends EventBase implements IVerbosityLimited {
    private String buildingName;
    private String recipeName;
    private int ingredientIndex;
    private String ingredientName;
    private Map<String, Integer> factoryScores;
    private String selectedFactoryName;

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

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public void setRecipeName(String recipeName) {
        this.recipeName = recipeName;
    }

    public void setIngredientIndex(int ingredientIndex) {
        this.ingredientIndex = ingredientIndex;
    }

    public void setIngredientName(String ingredientName) {
        this.ingredientName = ingredientName;
    }

    public void setFactoryScores(Map<String, Integer> factoryScores) {
        this.factoryScores = factoryScores;
    }

    public void setSelectedFactoryName(String selectedFactoryName) {
        this.selectedFactoryName = selectedFactoryName;
    }

    public SourceSelectionResultEvent(String buildingName, String recipeName, int ingredientIndex, String ingredientName, Map<String, Integer> factoryScores, String selectedFactoryName) {
        this.buildingName = buildingName;
        this.recipeName = recipeName;
        this.ingredientIndex = ingredientIndex;
        this.ingredientName = ingredientName;
        this.factoryScores = factoryScores;
        this.selectedFactoryName = selectedFactoryName;
    }

    public SourceSelectionResultEvent() {
    }

    public SourceSelectionResultEvent(String buildingName, String recipeName, int ingredientIndex, String ingredientName) {
        this.buildingName = buildingName;
        this.recipeName = recipeName;
        this.ingredientIndex = ingredientIndex;
        this.ingredientName = ingredientName;
    }

    @Override
    public int getVerbosity() {
        return 2;
    }

    @Override
    public void accept (IEventVisitor visitor) {
        visitor.visit(this);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SourceSelectionResultEvent that = (SourceSelectionResultEvent) o;
        return ingredientIndex == that.ingredientIndex && Objects.equals(buildingName, that.buildingName) && Objects.equals(recipeName, that.recipeName) && Objects.equals(ingredientName, that.ingredientName) && Objects.equals(factoryScores, that.factoryScores) && Objects.equals(selectedFactoryName, that.selectedFactoryName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(buildingName, recipeName, ingredientIndex, ingredientName, factoryScores, selectedFactoryName);
    }
}

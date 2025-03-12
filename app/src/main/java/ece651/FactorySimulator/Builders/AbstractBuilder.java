package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.FactorySimulationData;

public class AbstractBuilder {
    protected final FactorySimulationData data;
    public AbstractBuilder(FactorySimulationData data) {
        this.data = data;
    }

    public void build() {
        RecipeBuilder recipeBuilder = new RecipeBuilder(data);
        recipeBuilder.build();
        BuildingBuilder buildingBuilder = new BuildingBuilder(data);
        buildingBuilder.build();
    }
}

package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.FactorySimulationData;

public class AbstractBuilder {
    public AbstractBuilder() {
    }

    public void build(FactorySimulationData data) {
        RecipeBuilder recipeBuilder = new RecipeBuilder();
        recipeBuilder.build(data);
        TypeBuilder typeBuilder = new TypeBuilder();
        typeBuilder.build(data);
        BuildingBuilder buildingBuilder = new BuildingBuilder();
        buildingBuilder.build(data);
    }
}

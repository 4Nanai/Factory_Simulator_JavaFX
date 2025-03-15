package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.FactorySimulationData;

public class DataBuilder {
    protected final FactorySimulationData data;
    public DataBuilder(FactorySimulationData data) {
        this.data = data;
    }

    public void build() {
        RecipeBuilder recipeBuilder = new RecipeBuilder(data);
        recipeBuilder.build();
        TypeBuilder typeBuilder = new TypeBuilder(data);
        typeBuilder.build();
        BuildingBuilder buildingBuilder = new BuildingBuilder(data);
        buildingBuilder.build();
        RequestBuilder requestBuilder = new RequestBuilder(data);
        requestBuilder.build();
    }
}

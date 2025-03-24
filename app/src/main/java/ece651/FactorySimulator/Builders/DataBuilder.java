package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Events.IEventConsumer;
import ece651.FactorySimulator.FactorySimulationData;

public class DataBuilder {
    protected final FactorySimulationData data;
    protected final IEventConsumer eventConsumer;
    /**
     * Constructor for DataBuilder.
     *
     * @param data the FactorySimulationData contains all data
     */
    public DataBuilder(FactorySimulationData data, IEventConsumer eventConsumer) {
        this.data = data;
        this.eventConsumer = eventConsumer;
    }

    /**
     * Reconstructs the data with the correct types.
     */
    public void build() {
        RecipeBuilder recipeBuilder = new RecipeBuilder(data);
        recipeBuilder.build();
        TypeBuilder typeBuilder = new TypeBuilder(data);
        typeBuilder.build();
        BuildingBuilder buildingBuilder = new BuildingBuilder(data, eventConsumer);
        buildingBuilder.build();
        RequestBuilder requestBuilder = new RequestBuilder(data);
        requestBuilder.build();
        StepperBuilder stepperBuilder = new StepperBuilder(data);
        stepperBuilder.build();
    }
}

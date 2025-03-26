package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Events.IEventProducer;
import ece651.FactorySimulator.FactorySimulationData;

public class DataBuilder {
    protected final FactorySimulationData data;
    protected IEventProducer eventProducer = null;
    /**
     * Constructor for DataBuilder.
     *
     * @param data the FactorySimulationData contains all data
     */
    public DataBuilder(FactorySimulationData data) {
        this.data = data;
    }

    /**
     * Sets the event consumer.
     *
     * @param eventProducer the event producer to be build
     */
    public void setEventProducer(IEventProducer eventProducer) {
        this.eventProducer = eventProducer;
    }

    /**
     * Reconstructs the data with the correct types.
     */
    public void build() {
        RecipeBuilder recipeBuilder = new RecipeBuilder(data);
        recipeBuilder.build();

        TypeBuilder typeBuilder = new TypeBuilder(data);
        typeBuilder.build();

        RequestBuilder requestBuilder = new RequestBuilder(data);
        requestBuilder.build();

        RecipeSelectionPolicyBuilder recipeSelectionPolicyBuilder = new RecipeSelectionPolicyBuilder(data);
        recipeSelectionPolicyBuilder.build();

        BuildingBuilder buildingBuilder = new BuildingBuilder(data, eventProducer);
        buildingBuilder.build();

        StepperBuilder stepperBuilder = new StepperBuilder(data);
        stepperBuilder.build();
    }
}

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
        buildRecipes();
        buildTypes();
        buildRequests();
        buildPolicies();
        BuildBuilding();
        BuildStepper();
    }

    private void BuildStepper() {
        StepperBuilder stepperBuilder = new StepperBuilder(data);
        stepperBuilder.build();
    }

    private void BuildBuilding() {
        BuildingBuilder buildingBuilder = new BuildingBuilder(data, eventProducer);
        buildingBuilder.build();
    }

    private void buildRequests() {
        RequestBuilder requestBuilder = new RequestBuilder(data);
        requestBuilder.build();
    }

    private void buildTypes() {
        TypeBuilder typeBuilder = new TypeBuilder(data);
        typeBuilder.build();
    }

    private void buildRecipes() {
        RecipeBuilder recipeBuilder = new RecipeBuilder(data);
        recipeBuilder.build();
    }

    private void buildPolicies() {
        RecipeSelectionPolicyBuilder recipeSelectionPolicyBuilder = new RecipeSelectionPolicyBuilder(data);
        recipeSelectionPolicyBuilder.build();

        SourceSelectionPolicyBuilder sourceSelectionPolicyBuilder = new SourceSelectionPolicyBuilder(data);
        sourceSelectionPolicyBuilder.build();
    }
}

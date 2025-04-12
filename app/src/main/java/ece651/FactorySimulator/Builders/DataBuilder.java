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
        buildMetaData();
        buildSimulationBoard();
        buildPath();
    }

    private void buildMetaData() {
        buildRecipes();
        buildTypes();
        buildRequests();
        buildPolicies();
        buildCoordinate();
        buildBuilding();
        buildStepper();
    }

    private void buildPath() {
        PathBuilder pathBuilder = new PathBuilder(data);
        pathBuilder.build();
    }

    private void buildSimulationBoard() {
        SimulationBoardBuilder boardBuilder = new SimulationBoardBuilder(data);
        boardBuilder.build();
    }

    private void buildStepper() {
        StepperBuilder stepperBuilder = new StepperBuilder(data);
        stepperBuilder.build();
    }

    private void buildBuilding() {
        BuildingBuilder buildingBuilder = new BuildingBuilder(data, eventProducer);
        this.data.setEventQueue(eventProducer);
        buildingBuilder.build();
    }

    private void buildCoordinate() {
        BuildingCoordinateBuilder buildingCoordinateBuilder = new BuildingCoordinateBuilder(data);
        buildingCoordinateBuilder.build();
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

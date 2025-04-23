package ece651.FactorySimulator;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Events.IEventProducer;
import ece651.FactorySimulator.InputValidators.InputValidator;

import java.io.IOException;

public class TestUtility {
    public static final String doors1 = "src/test/resources/doors1.json";
    public static final String doors2 = "src/test/resources/doors2.json";
    public static final String doors2_ready_recipe_selection_test = "src/test/resources/PolicyJsonTestFile/doors2_ready_recipe_selection_test.json";
    public static final String doors1_mine_test_2 = "src/test/resources/doors1_mine_test_2.json";
    public static final String doors1_valid_circular_dependency = "src/test/resources/ValidatorJsonFiles/doors1_valid_circular_dependency.json";
    public static final String doors2_valid_but_weird_placement = "src/test/resources/BuildingPlacementTestFile/doors2_valid_but_weird_placement.json";
    public static final String door_simple_pipe_test = "src/test/resources/ResourcePipelineTestFile/door_simple_pipe_test.json";
    public static final String door_simple_pipe_test_save = "src/test/resources/ResourcePipelineTestFile/door_simple_pipe_test_save.json";
    public static final String storage1 = "src/test/resources/StorageJsonFiles/simpleStorage.json";
    public static final String doors1_with_route = "src/test/resources/doors1_with_route.json";
    public static final String doors1_with_route_after_delete_connection = "src/test/resources/doors1_with_route_after_delete_connection.json";
    public static final String doors1_new_type = "src/test/resources/NewBuildingTypeTestFile/doors1_new_type.json";
    public static final String doors1_new_type_with_cost = "src/test/resources/NewBuildingTypeTestFile/doors1_new_type_with_cost.json";
    public static final String doors1_cost_load_under_construction = "src/test/resources/NewBuildingTypeTestFile/doors1_cost_load_under_construction.json";


    public static FactorySimulationData getBuiltData(String fileName, IEventProducer eventProducer) throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(fileName);
        DataBuilder db = new DataBuilder(data);
        db.setEventProducer(eventProducer);
        db.build();
        return data;
    }

    public static void buildData(FactorySimulationData data, IEventProducer eventProducer) {
        DataBuilder db = new DataBuilder(data);
        db.setEventProducer(eventProducer);
        db.build();
    }

    public static FactorySimulationData getBuiltDataWithInputValidation(String fileName, IEventProducer eventProducer) throws IOException {
        FactorySimulationData data = FactorySimulationData.loadJsonToData(fileName);
        DataBuilder db = new DataBuilder(data);
        db.setEventProducer(eventProducer);
        db.build();
        InputValidator inputValidator = InputValidator.buildChain();
        String string = inputValidator.validateInput(data);
        if (string != null) {
            throw new IllegalArgumentException(string);
        }
        return data;
    }
}

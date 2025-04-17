package ece651.FactorySimulator.CLI.Commands;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Buildings.BuildingTypeTest;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TestUtility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class BuildCommandTest {
    private FactorySimulationData data;
    @BeforeEach
    void setUp() throws IOException {
        // Initialize any necessary objects or state before each test
        data = TestUtility.getBuiltData(BuildingTypeTest.doors1_build_factory_and_mine, new EventQueue());
    }

    @Test
    void testBuildFactory() {
        String[] args = {"'MyFactory'", "'Door Factory'", "at", "(1, 1)"};
        BuildCommand buildCommand = new BuildCommand();
        buildCommand.execute(args, data);
        assertNotNull(data.getSimulationBoard().getPlaceableAt(new Coordinate(1, 1)));
    }
}
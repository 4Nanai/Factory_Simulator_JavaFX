package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.FactorySimulationData;

public class SimulationBoardBuilder extends DataBuilder{
    /**
     * Constructor for DataBuilder.
     *
     * @param data the FactorySimulationData contains all data
     */
    public SimulationBoardBuilder(FactorySimulationData data) {
        super(data);
    }

    @Override
    public void build() {
        SimulationBoard simulationBoard = new SimulationBoard(data.getBoardWidth(), data.getBoardHeight());
        placeBuilding(simulationBoard, data);
        data.setSimulationBoard(simulationBoard);
    }

    /**
     * Place the building on the simulation board.
     *
     * @param simulationBoard the simulation board to place the building
     * @param data the FactorySimulationData contains all data
     */
    private void placeBuilding(SimulationBoard simulationBoard, FactorySimulationData data) {
        for (var entry : data.getBuildingPlacements().entrySet()) {
            var coordinate = entry.getKey();
            var building = entry.getValue();
            simulationBoard.addBuildingPlacement(coordinate, building);
        }
    }
}

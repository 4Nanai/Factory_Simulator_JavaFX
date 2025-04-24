package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Board.Path.PhantomPath;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.FactorySimulationData;

public class PathBuilder extends DataBuilder {
    /**
     * Constructor for DataBuilder.
     *
     * @param data the FactorySimulationData contains all data
     */
    public PathBuilder(FactorySimulationData data) {
        super(data);
    }

    /**
     * Reconstructs the data with the correct types.
     */
    @Override
    public void build() {
        SimulationBoard simulationBoard = data.getSimulationBoard();
        if (simulationBoard.getPaths().isEmpty()) {
            return;
        }
        for (var path : simulationBoard.getPaths()) {
            if (path instanceof PhantomPath phantomPath) {
                phantomPath.setData(data);
                data.getSequenceStepper().attach(phantomPath);
            }
            path.build(simulationBoard);
        }
    }
}

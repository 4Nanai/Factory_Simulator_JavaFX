package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.IPlaceable;
import ece651.FactorySimulator.Board.Path;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Routes.IConnectable;
import ece651.FactorySimulator.Routes.Route;

import java.util.List;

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
            buildPath(path, simulationBoard);
        }
    }

    /**
     * Build the path in the simulation board.
     *
     * @param path            the path to be built
     * @param simulationBoard the simulation board to build the path in
     */
    private void buildPath(Path path, SimulationBoard simulationBoard) {
        List<Coordinate> coordinates = path.getPath();
        if (coordinates.isEmpty()) {
            return;
        }

        IConnectable previousRoute = null;

        // Check and connect startPoint
        Coordinate startPoint = path.getStartPoint();
        if (startPoint != null) {
            IPlaceable placeableAt = simulationBoard.getPlaceableAt(startPoint);
            if (placeableAt instanceof IConnectable startConnectable) {
                previousRoute = startConnectable;
            }
            else if (placeableAt == null) {
                previousRoute = new Route(startPoint, simulationBoard);
            }
        }

        for (Coordinate coordinate : coordinates) {
            IConnectable currentRoute = new Route(coordinate, simulationBoard);

            if (previousRoute != null) {
                currentRoute.connectPrevious(previousRoute);
                previousRoute.addToBoard(simulationBoard);
            }

            previousRoute = currentRoute;
        }

        // Check and connect endPoint
        Coordinate endPoint = path.getEndPoint();
        if (endPoint != null) {
            IPlaceable placeableAt = simulationBoard.getPlaceableAt(endPoint);
            if (placeableAt instanceof IConnectable endConnectable) {
                endConnectable.connectPrevious(previousRoute);
            } else if (placeableAt == null) {
                IConnectable endRoute = new Route(endPoint, simulationBoard);
                endRoute.connectPrevious(previousRoute);
                endRoute.addToBoard(simulationBoard);
            }
        }

        previousRoute.addToBoard(simulationBoard);
    }
}

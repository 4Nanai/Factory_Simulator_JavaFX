package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.*;

public class BuildingCoordinateBuilder extends DataBuilder {

    private static final int MIN_DISTANCE = 5;
    private static final int MAX_DISTANCE = 10;
    private static final int MAX_BOARD_SIZE = 100;

    public BuildingCoordinateBuilder(FactorySimulationData data) {
        super(data);
    }

    private boolean validateCoordinate(List<Building> placedBuildings, Coordinate coordinate) {
        int row = coordinate.getRow();
        int column = coordinate.getColumn();
        // Must be at least MIN_DISTANCE away from all other buildings in BOTH dimensions
        for (Building other : placedBuildings) {
            int dx = Math.abs(row - other.getRow());
            int dy = Math.abs(column - other.getColumn());
            if (dx < MIN_DISTANCE || dy < MIN_DISTANCE) {
                return false;
            }
        }

        // Must be within MAX_DISTANCE of at least one building in both dimensions
        for (Building other : placedBuildings) {
            int dx = Math.abs(row - other.getRow());
            int dy = Math.abs(column - other.getColumn());

            if (dx <= MAX_DISTANCE && dy <= MAX_DISTANCE) {
                return true;
            }
        }

        return false;
    }

    private Coordinate bfsPlaceBuilding(List<Building> placedBuildings, Building building) {
        Queue<Coordinate> queue = new LinkedList<>();
        Set<Coordinate> visited = new HashSet<>();

        // Initialize the queue with the coordinates of placed buildings
        for (Building placedBuilding : placedBuildings) {
            queue.add(placedBuilding.getCoordinate());
            visited.add(placedBuilding.getCoordinate());
        }

        while (!queue.isEmpty()) {
            Coordinate current = queue.poll();

            // Generate possible coordinates around the current coordinate
            for (int dx = -MAX_DISTANCE; dx <= MAX_DISTANCE; dx++) {
                for (int dy = -MAX_DISTANCE; dy <= MAX_DISTANCE; dy++) {
                    if (Math.abs(dx) < MIN_DISTANCE && Math.abs(dy) < MIN_DISTANCE) {
                        continue;
                    }

                    Coordinate possibleCoordinate = current.add(dx, dy);

                    if (visited.contains(possibleCoordinate)) {
                        continue;
                    }

                    // Ensure place new Building within bounds
                    if (possibleCoordinate.getRow() < 0 || possibleCoordinate.getColumn() < 0 ||
                        possibleCoordinate.getRow() >= MAX_BOARD_SIZE || possibleCoordinate.getColumn() >= MAX_BOARD_SIZE) {
                        continue;
                    }

                    if (!visited.contains(possibleCoordinate) && validateCoordinate(placedBuildings, possibleCoordinate)) {
                        return possibleCoordinate;
                    }

                    visited.add(possibleCoordinate);
                    queue.add(possibleCoordinate);
                }
            }
        }

        throw new RuntimeException("Failed to find coordinate for building " + building.getName() + "\n Try to increase the board size");
    }

    @Override
    public void build() {
        List<Building> placedBuildings = new ArrayList<>();
        List<Building> notPlacedBuildings = new ArrayList<>();
        // Record the maximum row and column values
        int maxRow = 0;
        int maxColumn = 0;

        for (Building building : data.getBuildings()) {
            if (building.getRow() != null && building.getColumn() != null) {
                placedBuildings.add(building);
                // Update maxRow and maxColumn
                maxRow = Math.max(maxRow, building.getRow());
                maxColumn = Math.max(maxColumn, building.getColumn());
            } else if (building.getRow() == null && building.getColumn() == null) {
                notPlacedBuildings.add(building);
            }
        }

        // If no buildings have coordinates, place the first one at origin
        if (placedBuildings.isEmpty() && !notPlacedBuildings.isEmpty()) {
            Building firstBuilding = notPlacedBuildings.remove(0);
            firstBuilding.setCoordinate(new Coordinate(0, 0));
            placedBuildings.add(firstBuilding);
        }

        // Place remaining buildings without coordinates
        while(!notPlacedBuildings.isEmpty()) {
            Building building = notPlacedBuildings.remove(0);
            Coordinate tried = bfsPlaceBuilding(placedBuildings, building);
            building.setCoordinate(tried);
            placedBuildings.add(building);
            // Update maxRow and maxColumn
            maxRow = Math.max(maxRow, tried.getRow());
            maxColumn = Math.max(maxColumn, tried.getColumn());
        }
        // Update the maximum row and column values in the data
        data.setBoardHeight(maxRow + MAX_DISTANCE);
        data.setBoardWidth(maxColumn + MAX_DISTANCE);
    }
}

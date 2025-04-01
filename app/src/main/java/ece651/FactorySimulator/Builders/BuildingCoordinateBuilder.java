package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.ArrayList;
import java.util.List;

public class BuildingCoordinateBuilder extends DataBuilder {

    private static final int MIN_DISTANCE = 5;
    private static final int MAX_DISTANCE = 10;
    private static final int MAX_ATTEMPTS = 1000;

    public BuildingCoordinateBuilder(FactorySimulationData data) {
        super(data);
    }

    private boolean validateCoordinate(List<Building> placedBuildings, int x, int y) {
        // Must be at least MIN_DISTANCE away from all other buildings in BOTH dimensions
        for (Building other : placedBuildings) {
            int dx = Math.abs(x - other.getX());
            int dy = Math.abs(y - other.getY());

            if (dx < MIN_DISTANCE || dy < MIN_DISTANCE) {
                return false;
            }
        }

        // Must be within MAX_DISTANCE of at least one building in each dimension
        boolean withinXRange = false;
        boolean withinYRange = false;

        for (Building other : placedBuildings) {
            int dx = Math.abs(x - other.getX());
            if (dx <= MAX_DISTANCE) {
                withinXRange = true;
            }

            int dy = Math.abs(y - other.getY());
            if (dy <= MAX_DISTANCE) {
                withinYRange = true;
            }

            if (withinXRange && withinYRange) {
                break;
            }
        }

        return withinXRange && withinYRange;
    }

    private void placeBuilding(List<Building> placedBuildings, Building building) {
        for(int i = 0; i < MAX_ATTEMPTS; ++i) {
            // Select a random reference building
            int index = (int) (Math.random() * placedBuildings.size());
            Building reference = placedBuildings.get(index);

            // Generate x and y offsets that will be MIN_DISTANCE away but within MAX_DISTANCE
            // of at least one building
            int dx = MIN_DISTANCE + (int) (Math.random() * (MAX_DISTANCE - MIN_DISTANCE) / 2);
            int dy = MIN_DISTANCE + (int) (Math.random() * (MAX_DISTANCE - MIN_DISTANCE) / 2);

            // Randomly choose direction
            if (Math.random() > 0.5) dx = -dx;
            if (Math.random() > 0.5) dy = -dy;

            if (validateCoordinate(placedBuildings, reference.getX() + dx, reference.getY() + dy)) {
                building.setX(reference.getX() + dx);
                building.setY(reference.getY() + dy);
                return;
            }
        }

        throw new RuntimeException("Failed to find coordinate for building " + building.getName()
                + " after " + MAX_ATTEMPTS + " attempts");
    }

    @Override
    public void build() {
        List<Building> placedBuildings = new ArrayList<>();
        List<Building> notPlacedBuildings = new ArrayList<>();

        for (Building building : data.getBuildings()) {
            if (building.getX() != null && building.getY() != null) {
                placedBuildings.add(building);
            } else {
                notPlacedBuildings.add(building);
            }
        }

        // If no buildings have coordinates, place the first one at origin
        if (placedBuildings.isEmpty() && !notPlacedBuildings.isEmpty()) {
            Building firstBuilding = notPlacedBuildings.remove(0);
            firstBuilding.setX(0);
            firstBuilding.setY(0);
            placedBuildings.add(firstBuilding);
        }

        // Place remaining buildings without coordinates
        while(!notPlacedBuildings.isEmpty()) {
            Building building = notPlacedBuildings.remove(0);
            placeBuilding(placedBuildings, building);
            placedBuildings.add(building);
        }
    }
}

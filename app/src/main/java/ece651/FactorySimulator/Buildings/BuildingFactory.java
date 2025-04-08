package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Buildings.Info.FactoryInfo;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Types.Type;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class BuildingFactory {
    private static final Map<String, Function<Object[], Building>> buildingMap = new HashMap<>();

    public BuildingFactory() {
        registerBuilding();
    }

    private static void registerBuilding() {
        buildingMap.put("Factory", args -> {
            if (args.length == 4 &&
                    args[0] instanceof String factoryName &&
                    args[1] instanceof String typeName &&
                    args[2] instanceof Coordinate coordinate &&
                    args[3] instanceof FactorySimulationData data) {
                return new Factory(factoryName, typeName, coordinate, data);
            }
            throw new IllegalArgumentException("Invalid arguments for Factory");
        });
        buildingMap.put("Mine", args -> {
            if (args.length == 4 &&
                    args[0] instanceof String name &&
                    args[1] instanceof String[] mineName &&
                    args[2] instanceof Coordinate coordinate &&
                    args[3] instanceof  FactorySimulationData data) {
                return new Mine(name, List.of(mineName), coordinate, data);
            }
            throw new IllegalArgumentException("Invalid arguments for Mine:\nUsing <String buildingName, String[] mineName, Coordinate coordinate, FactorySimulationData data>");
        });
        // add Storage and other buildings here
    }

    /**
     * Creates a Building instance based on the type and arguments.
     *
     * @param type the type of the Building
     * @param args the arguments for the constructor
     * @return the created Building instance
     */
    private Building createBuilding(String type, Object... args) {
        Function<Object[], Building> constructor = buildingMap.get(type);
        if (constructor != null) {
            Building building = constructor.apply(args);
            building.addToData();
            return building;
        }
        throw new IllegalArgumentException("Unknown BuildingType: " + type);
    }

    public Building createFactory(String buildingName, BuildingType buildingType, Coordinate coordinate, FactorySimulationData data) {
        Object[] args;
        if (buildingType.getType().equalsIgnoreCase("Factory") &&
                buildingType.getBuildingInfo() instanceof FactoryInfo factoryInfo) {
            List<String> recipes = factoryInfo.getRecipes();
            Type type = new Type(buildingName, recipes);
            data.addTypeToData(type);
            args = new Object[] {buildingName, type.getName(), coordinate, data};
        } else {
            throw new IllegalArgumentException("Build Factory " + buildingName + " failed: buildingType is not Factory or buildingInfo is not FactoryInfo");
        }
        return createBuilding("Factory", args);
    }

    public Building createMine(String buildingName, BuildingType buildingType, FactorySimulationData data) {
        // TODO: parse buildingType to create a Mine
        return createBuilding("Mine");
    }

    // TODO: add methods for creating other building types
}

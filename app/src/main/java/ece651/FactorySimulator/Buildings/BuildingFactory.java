package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Types.Info.DronePortInfo;
import ece651.FactorySimulator.Types.Info.MineInfo;
import ece651.FactorySimulator.Types.Info.StorageInfo;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Types.BuildingType;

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
        buildingMap.put(BuildingType.TYPE_FACTORY, args -> {
            if (args.length == 4 &&
                    args[0] instanceof String factoryName &&
                    args[1] instanceof String typeName &&
                    args[2] instanceof Coordinate coordinate &&
                    args[3] instanceof FactorySimulationData data) {
                return new Factory(factoryName, typeName, coordinate, data);
            }
            throw new IllegalArgumentException("Invalid arguments for Factory");
        });
        buildingMap.put(BuildingType.TYPE_MINE, args -> {
            if (args.length == 4 &&
                    args[0] instanceof String name &&
                    args[1] instanceof String[] mineName &&
                    args[2] instanceof Coordinate coordinate &&
                    args[3] instanceof  FactorySimulationData data) {
                return new Mine(name, List.of(mineName), coordinate, data);
            }
            throw new IllegalArgumentException("Invalid arguments for Mine:\nUsing <String buildingName, String[] mineName, Coordinate coordinate, FactorySimulationData data>");
        });
        buildingMap.put(BuildingType.TYPE_STORAGE, args -> {
            if (args.length == 6 &&
                    args[0] instanceof String name &&
                    args[1] instanceof String itemType &&
                    args[2] instanceof Integer capacity &&
                    args[3] instanceof Double priority &&
                    args[4] instanceof Coordinate coordinate &&
                    args[5] instanceof FactorySimulationData data) {
                return new Storage(name, itemType, capacity, priority, coordinate, data);
            }
            throw new IllegalArgumentException("Invalid arguments for Storage:\nUsing <String name, String itemType, Integer capacity, Double priority, Coordinate coordinate, FactorySimulationData data>");
        });
        buildingMap.put(BuildingType.TYPE_DRONE_PORT, args -> {
            if (args.length == 3 &&
                    args[0] instanceof String name &&
                    args[1] instanceof Coordinate coordinate &&
                    args[2] instanceof FactorySimulationData data) {
                return new DronePort(name, coordinate, data);
            }
            throw new IllegalArgumentException("Invalid arguments for DronePort:\nUsing <String name, Coordinate coordinate, FactorySimulationData data>");
        });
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
        Building building = constructor.apply(args);
        building.addToData();
        return building;
    }

    public Building createFactory(String buildingName, BuildingType buildingType, Coordinate coordinate, FactorySimulationData data) {
        Object[] args;
        if (buildingType.getType().equals(BuildingType.TYPE_FACTORY)) {
            args = new Object[] {buildingName, buildingType.getName(), coordinate, data};
        } else {
            throw new IllegalArgumentException("Build Factory " + buildingName + " failed: buildingType is not Factory or buildingInfo is not FactoryInfo");
        }
        return createBuilding(BuildingType.TYPE_FACTORY, args);
    }

    public Building createMine(String buildingName, BuildingType buildingType, Coordinate coordinate, FactorySimulationData data) {
        Object[] args;
        if (buildingType.getType().equalsIgnoreCase(BuildingType.TYPE_MINE) &&
                buildingType.getBuildingInfo() instanceof MineInfo mineInfo) {
            String[] mineName = mineInfo.getMines().toArray(new String[0]);
            args = new Object[] {buildingName, mineName, coordinate, data};
        } else {
            throw new IllegalArgumentException("Build Mine " + buildingName + " failed: buildingType is not Mine or buildingInfo is not MineInfo");
        }
        return createBuilding(BuildingType.TYPE_MINE, args);
    }

    public Building createStorage(String buildingName, BuildingType buildingType, Coordinate coordinate, FactorySimulationData data) {
        Object[] args;
        if (buildingType.getType().equalsIgnoreCase(BuildingType.TYPE_STORAGE) &&
                buildingType.getBuildingInfo() instanceof StorageInfo storageInfo) {
            String itemType = storageInfo.getItemTypeStored();
            int capacity = storageInfo.getCapacity();
            double priority = storageInfo.getPriority();
            args = new Object[] {buildingName, itemType, capacity, priority, coordinate, data};
        } else {
            throw new IllegalArgumentException("Build Storage " + buildingName + " failed: buildingType is not Storage or buildingInfo is not StorageInfo");
        }
        return createBuilding(BuildingType.TYPE_STORAGE, args);
    }

    public Building createDronePort(String buildingName, BuildingType buildingType, Coordinate coordinate, FactorySimulationData data) {
        Object[] args;
        if (buildingType.getType().equalsIgnoreCase(BuildingType.TYPE_DRONE_PORT)) {
            args = new Object[] {buildingName, coordinate, data};
        } else {
            throw new IllegalArgumentException("Build DronePort " + buildingName + " failed: buildingType is not DronePort");
        }
        return createBuilding(BuildingType.TYPE_DRONE_PORT, args);
    }

    /**
     * Creates a PhantomBuilding instance.
     * @param buildingName building name
     * @param buildingType building type
     * @param coordinate coordinate
     * @param data FactorySimulationData
     * @return a PhantomBuilding instance
     */
    public Building create(String buildingName, BuildingType buildingType, Coordinate coordinate, FactorySimulationData data) {
        if (buildingType.getCost().isEmpty()) {
            return createRealBuilding(buildingName, buildingType, coordinate, data);
        }
        PhantomBuilding phantomBuilding = new PhantomBuilding(buildingName, buildingType, coordinate, data);
        phantomBuilding.sendConstructionRequest();
        // Add the building to the data
        data.addPhantomBuildingToData(phantomBuilding);
        return phantomBuilding;
    }

    /**
     * Creates a real building instance based on the building type.
     * @param buildingName building name
     * @param buildingType building type
     * @param coordinate coordinate
     * @param data FactorySimulationData
     * @return a real building instance
     */
    public Building createRealBuilding(String buildingName, BuildingType buildingType, Coordinate coordinate, FactorySimulationData data) {
        return switch (buildingType.getType()) {
            case BuildingType.TYPE_FACTORY -> createFactory(buildingName, buildingType, coordinate, data);
            case BuildingType.TYPE_MINE -> createMine(buildingName, buildingType, coordinate, data);
            case BuildingType.TYPE_STORAGE -> createStorage(buildingName, buildingType, coordinate, data);
            case BuildingType.TYPE_DRONE_PORT -> createDronePort(buildingName, buildingType, coordinate, data);
            default -> throw new IllegalArgumentException("Invalid building type: " + buildingType.getType());
        };
    }

    /**
     * Creates a real building instance based on the PhantomBuilding.
     * @param building the PhantomBuilding instance
     * @return a real building instance
     */
    public Building createRealBuilding(PhantomBuilding building) {
        return createRealBuilding(building.name, building.buildingType, building.getCoordinate(), building.data);
    }
}

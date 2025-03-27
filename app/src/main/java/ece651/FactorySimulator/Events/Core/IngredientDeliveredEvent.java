package ece651.FactorySimulator.Events.Core;

import ece651.FactorySimulator.Events.IEventVisitor;
import ece651.FactorySimulator.Events.IVerbosityLimited;

import java.util.Map;

public class IngredientDeliveredEvent extends EventBase implements IVerbosityLimited {
    private final String ingredientName;
    private final String sourceBuildingName;
    private final String targetBuildingName;
    private final int timestamp;
    private final Map<Integer, String> readyRecipes;

    public String getIngredientName() {
        return ingredientName;
    }

    public String getSourceBuildingName() {
        return sourceBuildingName;
    }

    public String getTargetBuildingName() {
        return targetBuildingName;
    }

    public int getTimestamp() {
        return timestamp;
    }

    public Map<Integer, String> getReadyRecipes() {
        return readyRecipes;
    }

    public IngredientDeliveredEvent(String ingredientName, String sourceBuildingName, String targetBuildingName, int timestamp, Map<Integer, String> readyRecipes) {
        this.ingredientName = ingredientName;
        this.sourceBuildingName = sourceBuildingName;
        this.targetBuildingName = targetBuildingName;
        this.timestamp = timestamp;
        this.readyRecipes = readyRecipes;
    }

    @Override
    public int getVerbosity() {
        return 1;
    }

//    @Override
//    public String toString() {
//        return "IngredientDeliveredEvent{" +
//                "ingredientName='" + ingredientName + '\'' +
//                ", sourceBuildingName='" + sourceBuildingName + '\'' +
//                ", targetBuildingName='" + targetBuildingName + '\'' +
//                ", timestamp=" + timestamp +
//                ", readyRecipes=" + readyRecipes +
//                '}';
//    }

    @Override
    public void accept (IEventVisitor visitor) {
        visitor.visit(this);
    }
}

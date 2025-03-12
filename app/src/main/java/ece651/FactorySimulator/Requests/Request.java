package ece651.FactorySimulator.Requests;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Recipes.Recipe;

public abstract class Request {
    private final int uid; // Unique Request id
    private final Recipe recipe;
    private final Building source;
    private final Building dest;

    public Request(Recipe recipe, Building source, Building dest) {
        uid = UidGenerator.getInstance().getUid();
        this.recipe = recipe;
        this.source = source;
        this.dest = dest;
    }

    public int getUid() {
        return uid;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public Building getSource() {
        return source;
    }

    public Building getDest() {
        return dest;
    }
}

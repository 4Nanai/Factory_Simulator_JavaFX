package ece651.FactorySimulator.Requests;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Recipes.Recipe;

public class Request {
    protected final int uid; // Unique Request id
    protected final Recipe recipe;
    protected final Building source;
    protected final Building dest;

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

package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Recipes.Recipe;

public class Mine extends Building{
    private final Recipe mine;

    public Mine(Building building, Recipe mine) {
        super(building);
        this.mine = mine;
    }
}

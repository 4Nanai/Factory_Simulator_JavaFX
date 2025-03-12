package ece651.FactorySimulator.Requests;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Recipes.Recipe;

public class UserRequest extends Request{
    public UserRequest(Recipe recipe, Building dest) {
        super(recipe, null, dest);
    }

    @Override
    public Building getSource() {
        return null;
    }
}

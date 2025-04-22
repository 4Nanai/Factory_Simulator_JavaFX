package ece651.FactorySimulator.Buildings.Info;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FactoryInfo extends BuildingInfo {

    @JsonProperty("recipes")
    private final List<String> recipes = new ArrayList<>();

    public FactoryInfo() {
        super("Factory");
    }

    public List<String> getRecipes() {
        return recipes;
    }

    @JsonIgnore
    @Override
    public List<String> getRecipesName() {
        return recipes;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        FactoryInfo that = (FactoryInfo) object;
        return Objects.equals(recipes, that.recipes);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(recipes);
    }


}

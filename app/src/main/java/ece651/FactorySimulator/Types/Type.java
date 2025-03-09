package ece651.FactorySimulator.Types;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Recipes.Recipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Type {
    @JsonProperty("name")
    private String name;
    @JsonProperty("recipes")
    private final List<String> recipesName = new ArrayList<>();

    private final List<Recipe> recipes = new ArrayList<>();

    /**
     * Gets the name of the type.
     *
     * @return the name of the type
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the list of recipe names.
     *
     * @return the list of recipe names
     */
    @JsonGetter("recipes")
    public List<String> getRecipesName() {
        return recipesName;
    }

    /**
     * Gets the list of recipes.
     *
     * @return the list of recipes
     */
    public List<Recipe> getRecipes() {
        return recipes;
    }

    /**
     * Returns a string representation of the type.
     *
     * @return a string representation of the type
     */
    @Override
    public String toString() {
        return "\n  type{" +
                "\n   name='" + name + '\'' +
                "\n   recipesName=" + recipesName +
                "\n  }";
    }

    /**
     * Checks if this type is equal to another object.
     *
     * @param o the object to compare with
     * @return true if this type is equal to the other object, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Type type = (Type) o;
        return Objects.equals(name, type.name) &&
                Objects.equals(recipesName, type.recipesName) &&
                Objects.equals(recipes, type.recipes);
    }

    /**
     * Returns the hash code of this type.
     *
     * @return the hash code of this type
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, recipesName, recipes);
    }
}
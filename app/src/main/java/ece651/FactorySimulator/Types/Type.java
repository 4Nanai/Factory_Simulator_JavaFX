package ece651.FactorySimulator.Types;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Type {
    @JsonProperty("name")
    private String name;
    @JsonProperty("recipes")
    private final List<String> recipesName = new ArrayList<>();

    public Type() {
    }

    public Type(String name, List<String> recipesName) {
        this.name = name;
        this.recipesName.addAll(recipesName);
    }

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
     * Checks if the type has a recipe.
     * @param recipeName is the name of the recipe
     * @return true if the type has the recipe, false otherwise
     */
    @JsonIgnore
    public boolean hasRecipe(String recipeName) {
        return recipesName.contains(recipeName);
    }

    /**
     * Returns a string representation of the type.
     *
     * @return a string representation of the type
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < recipesName.size(); i++) {
            sb.append(recipesName.get(i));
            if (i < recipesName.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return "type \"" + name + "\" : " + sb;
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
                Objects.equals(recipesName, type.recipesName);
    }

    /**
     * Returns the hash code of this type.
     *
     * @return the hash code of this type
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, recipesName);
    }
}
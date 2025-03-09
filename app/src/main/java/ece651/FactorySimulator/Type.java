package ece651.FactorySimulator;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Type {
    @JsonProperty("name")
    private String name;
    @JsonProperty("recipes")
    private final List<String> recipesName = new ArrayList<>();
    private final List<Recipe> recipes = new ArrayList<>();

    @Override
    public String toString() {
        return "\n  type{" +
                "\n   name='" + name + '\'' +
                "\n   recipesName=" + recipesName +
                "\n  }";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Type type = (Type) o;
        return Objects.equals(name, type.name) &&
                Objects.equals(recipesName, type.recipesName) &&
                Objects.equals(recipes, type.recipes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, recipesName, recipes);
    }
}

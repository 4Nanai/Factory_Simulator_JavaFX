package ece651.FactorySimulator;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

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
}

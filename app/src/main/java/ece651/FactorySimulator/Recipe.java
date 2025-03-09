package ece651.FactorySimulator;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Recipe {
    @JsonProperty("output")
    private String output;
    @JsonProperty("ingredients")
    private final Map<String, Integer> ingredients = new HashMap<>();
    @JsonProperty("latency")
    private int latency;

    @Override
    public String toString() {
        return "\n  Recipe{" +
                "\n   output='" + output + '\'' +
                "\n   ingredients=" + ingredients +
                "\n   latency=" + latency +
                "\n  }";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Recipe recipe = (Recipe) o;
        return latency == recipe.latency &&
                Objects.equals(output, recipe.output) &&
                Objects.equals(ingredients, recipe.ingredients);
    }

    @Override
    public int hashCode() {
        return Objects.hash(output, ingredients, latency);
    }
}

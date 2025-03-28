package ece651.FactorySimulator.Recipes;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.*;

public class Recipe {
    @JsonProperty("output")
    private String output;
    @JsonProperty("ingredients")
    private final Map<String, Integer> ingredients = new LinkedHashMap<>();
    @JsonProperty("latency")
    private int latency;
    @JsonIgnore
    protected FactorySimulationData data = null;
    /**
     * Default constructor.
     */
    public Recipe() {
    }

    /**
     * Copy constructor.
     *
     * @param recipe the Recipe object to copy
     */
    public Recipe(Recipe recipe, FactorySimulationData data) {
        this.output = recipe.output;
        this.ingredients.putAll(recipe.ingredients);
        this.latency = recipe.latency;
        this.data = data;
    }

    /**
     * Gets the output of the recipe.
     *
     * @return the output of the recipe
     */
    public String getOutput() {
        return output;
    }

    @JsonIgnore
    public List<String> getIngredients() {
        return List.copyOf(ingredients.keySet());
    }

    @JsonIgnore
    public Map<String, Integer> getIngredientsMap() {
        return new HashMap<>(ingredients);
    }


    @JsonIgnore
    public int getIngredientAmount(String ingredient) {
        return ingredients.getOrDefault(ingredient, 0);
    }

    public int getLatency() {
        return latency;
    }

//    @JsonIgnore
//    public Map<String, Integer> getIngredientsMap() {
//        return new LinkedHashMap<>(ingredients);
//    }

    /**
     * Checks if the recipe needs ingredients to be processed.
     *
     * @return true if the recipe needs ingredients, false otherwise
     */
    @JsonIgnore
    public boolean isProcessed() {
        return !ingredients.isEmpty();
    }

    /**
     * Checks if the recipe is a raw material.
     *
     * @return true if the recipe is raw, false otherwise
     */
    @JsonIgnore
    public boolean isRaw() {
        return ingredients.isEmpty();
    }

    /**
     * Returns a string representation of the recipe.
     *
     * @return a string representation of the recipe
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (ingredients.isEmpty()) {
            sb.append("Raw material");
        } else {
            sb.append("[");
            for (Map.Entry<String, Integer> entry : ingredients.entrySet()) {
                sb.append(entry.getKey()).append("=").append(entry.getValue());
                if (entry != ingredients.entrySet().toArray()[ingredients.size() - 1]) {
                    sb.append(", ");
                }
            }
            sb.append("]");
        }
        return "Recipe\"" + output + "\" : " + sb;
    }

    /**
     * Checks if this recipe is equal to another object.
     *
     * @param o the object to compare with
     * @return true if this recipe is equal to the other object, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Recipe recipe = (Recipe) o;
        return latency == recipe.latency &&
                Objects.equals(output, recipe.output) &&
                Objects.equals(ingredients, recipe.ingredients);
    }

    /**
     * Returns the hash code of this recipe.
     *
     * @return the hash code of this recipe
     */
    @Override
    public int hashCode() {
        return Objects.hash(output, ingredients, latency);
    }
}
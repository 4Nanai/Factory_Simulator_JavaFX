package ece651.FactorySimulator.Requests;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RecipeWrappedRequest extends Request{

    @JsonProperty("recipe_wrapped")
    private boolean isRecipeWrapped = true;

    public RecipeWrappedRequest() {}

    public RecipeWrappedRequest(Request request) {
        super();
        this.recipe = request.recipe;
        this.latency = request.latency;
    }

    public RecipeWrappedRequest(String ingredient, int ingredientLatency) {
        super();
        this.recipe = ingredient;
        this.latency = ingredientLatency;
    }

    @Override
    public boolean equals(Object o) {
        if (!this.getClass().equals(o.getClass())) return false;
        RecipeWrappedRequest other = (RecipeWrappedRequest) o;
        return this.recipe.equals(other.getRecipeName());
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}

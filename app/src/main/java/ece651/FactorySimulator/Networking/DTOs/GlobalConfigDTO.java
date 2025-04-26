package ece651.FactorySimulator.Networking.DTOs;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class GlobalConfigDTO {
    @JsonProperty("verbosity")
    private Integer verbosity;
    @JsonProperty("recipe_policy")
    private String recipePolicy;
    @JsonProperty("source_policy")
    private String sourcePolicy;

    public GlobalConfigDTO() {
    }

    public GlobalConfigDTO(Integer verbosity, String recipePolicy, String sourcePolicy) {
        this.verbosity = verbosity;
        this.recipePolicy = recipePolicy;
        this.sourcePolicy = sourcePolicy;
    }

    public Integer getVerbosity() {
        return verbosity;
    }

    public void setVerbosity(Integer verbosity) {
        this.verbosity = verbosity;
    }

    public String getRecipePolicy() {
        return recipePolicy;
    }

    public void setRecipePolicy(String recipePolicy) {
        this.recipePolicy = recipePolicy;
    }

    public String getSourcePolicy() {
        return sourcePolicy;
    }

    public void setSourcePolicy(String sourcePolicy) {
        this.sourcePolicy = sourcePolicy;
    }
}

package ece651.FactorySimulator.Networking.DTOs;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BuildingPolicyDTO {
    @JsonProperty("building_name")
    private String buildingName;

    @JsonProperty("source_policy")
    private String sourcePolicy;

    @JsonProperty("recipe_policy")
    private String recipePolicy;

    public BuildingPolicyDTO() {
    }

    public BuildingPolicyDTO(String buildingName, String sourcePolicy, String recipePolicy) {
        this.buildingName = buildingName;
        this.sourcePolicy = sourcePolicy;
        this.recipePolicy = recipePolicy;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public String getSourcePolicy() {
        return sourcePolicy;
    }

    public void setSourcePolicy(String sourcePolicy) {
        this.sourcePolicy = sourcePolicy;
    }

    public String getRecipePolicy() {
        return recipePolicy;
    }

    public void setRecipePolicy(String recipePolicy) {
        this.recipePolicy = recipePolicy;
    }
}

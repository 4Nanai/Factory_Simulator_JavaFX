package ece651.FactorySimulator.Networking.DTOs;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GameProgressCreateDTO {
    @JsonProperty("name")
    private String name;
    @JsonProperty("init_json_name")
    private String initJsonName;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getInitJsonName() {
        return initJsonName;
    }

    public void setInitJsonName(String initJsonName) {
    }

    public GameProgressCreateDTO() {
    }

    public GameProgressCreateDTO(String name, String initJsonName) {
        this.name = name;
        this.initJsonName = initJsonName;
    }
}

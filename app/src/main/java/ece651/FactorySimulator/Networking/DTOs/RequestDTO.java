package ece651.FactorySimulator.Networking.DTOs;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RequestDTO {
    @JsonProperty("building")
    private String building;

    @JsonProperty("item")
    private String item;

    public RequestDTO() {
    }

    public RequestDTO(String building, String item) {
        this.building = building;
        this.item = item;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }

    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        this.item = item;
    }
}

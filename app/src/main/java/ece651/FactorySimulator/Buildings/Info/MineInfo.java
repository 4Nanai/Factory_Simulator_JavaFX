package ece651.FactorySimulator.Buildings.Info;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class MineInfo extends BuildingInfo {

    @JsonProperty("mine")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<String> mines;

    public MineInfo() {
        super("Mine");
    }

    public List<String> getMines() {
        return mines;
    }

}

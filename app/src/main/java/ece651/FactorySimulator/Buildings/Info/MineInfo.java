package ece651.FactorySimulator.Buildings.Info;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MineInfo extends BuildingInfo {

    @JsonProperty("mine")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<String> mines = new ArrayList<>();

    public MineInfo() {
        super("Mine");
    }

    public List<String> getMines() {
        return mines;
    }

    @JsonIgnore
    @Override
    public List<String> getRecipesName() {
        return mines;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        MineInfo mineInfo = (MineInfo) object;
        return Objects.equals(mines, mineInfo.mines);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(mines);
    }
}

package ece651.FactorySimulator;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.HashMap;
import java.util.Map;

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
}

package ece651.FactorySimulator.Networking.DTOs;

import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.FactorySimulationData;

import java.util.List;

public class SimulationResponseDTO {
    @JsonProperty("step_status")
    private StepStatusDTO stepStatus;

    @JsonProperty("events")
    private List<String> events;

    @JsonProperty("data")
    private FactorySimulationData data;

    public SimulationResponseDTO() {

    }

    public SimulationResponseDTO(FactorySimulationData data, List<String> events, StepStatusDTO stepStatus) {
        this.data = data;
        this.events = events;
        this.stepStatus = stepStatus;
    }

    public FactorySimulationData getData() {
        return data;
    }

    public void setData(FactorySimulationData data) {
        this.data = data;
    }

    public List<String> getEvents() {
        return events;
    }

    public void setEvents(List<String> events) {
        this.events = events;
    }

    public StepStatusDTO getStepStatus() {
        return stepStatus;
    }

    public void setStepStatus(StepStatusDTO stepStatus) {
        this.stepStatus = stepStatus;
    }
}

package ece651.FactorySimulator.Networking.DTOs;

import com.fasterxml.jackson.annotation.JsonProperty;

public class StepStatusDTO {
    @JsonProperty("can_step")
    private boolean canStep;

    @JsonProperty("status")
    private String status;

    public StepStatusDTO() {

    }

    public StepStatusDTO(boolean canStep, String status) {
        this.canStep = canStep;
        this.status = status;
    }

    public boolean getCanStep() {
        return canStep;
    }

    public void setCanStep(boolean canStep) {
        this.canStep = canStep;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

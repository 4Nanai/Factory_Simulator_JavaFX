package ece651.FactorySimulator.Resources;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path;
import ece651.FactorySimulator.Board.PathFinder;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.TimeStamp.ISteppable;

import java.util.Objects;

public class ResourcePipeline implements ISteppable {
    @JsonProperty("path")
    private Path pipelinePath;

    @JsonProperty("length")
    private int pipelineLength = 0;

    @JsonProperty("latency")
    private int pipelineLatency = 0;

    @JsonProperty("position")
    private Coordinate currentPosition;

    @JsonProperty("destination")
    private String destination;

    @JsonProperty("resource")
    private String resource;

    @JsonProperty("status")
    private PipeStatus status = PipeStatus.INITIALIZED;

    @JsonProperty("current_time")
    private int CURRENT_TIME = 0;

    public ResourcePipeline() {}

    public ResourcePipeline(Request request, Coordinate startPoint, Coordinate endPoint, FactorySimulationData data) {
        SimulationBoard simulationBoard = data.getSimulationBoard();
        try {
            this.pipelinePath = PathFinder.findShortestPath(simulationBoard, startPoint, endPoint);
            this.pipelineLength = pipelinePath.getPathLength();
            this.pipelineLatency = pipelineLength + 1;
            this.currentPosition = pipelinePath.getStartPoint();
        } catch (IllegalArgumentException ignored) {}
        this.destination = request.getSourceFactoryName();
        this.resource = request.getRecipeName();
    }


    @Override
    @JsonIgnore
    public String getName() {
        return this.toString();
    }

    @Override
    public void deliverResource(int GLOBAL_TIME) {
        if (this.CURRENT_TIME == GLOBAL_TIME) {
            return;
        }
        this.status = PipeStatus.IN_PROGRESS;
        if (this.pipelineLatency > 0) {
            this.pipelineLatency--;
            if (this.pipelinePath != null && this.pipelineLatency > 0) this.currentPosition = this.pipelinePath.getPath().get(this.pipelineLength - this.pipelineLatency);
        }
        if (this.pipelineLatency == 0) {
            if (this.pipelinePath != null) this.currentPosition = this.pipelinePath.getEndPoint();
            this.status = PipeStatus.ARRIVED;
        }
        this.CURRENT_TIME = GLOBAL_TIME;
    }

    public PipeStatus getStatus() {
        return status;
    }

    public String getDestination() {
        return destination;
    }

    public String getResource() {
        return resource;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        ResourcePipeline that = (ResourcePipeline) object;
        return pipelineLength == that.pipelineLength && pipelineLatency == that.pipelineLatency && CURRENT_TIME == that.CURRENT_TIME && Objects.equals(pipelinePath, that.pipelinePath) && Objects.equals(currentPosition, that.currentPosition) && Objects.equals(destination, that.destination) && Objects.equals(resource, that.resource) && status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(pipelinePath, pipelineLength, pipelineLatency, currentPosition, destination, resource, status, CURRENT_TIME);
    }

    @Override
    public String toString() {
        return "Pipeline for " + this.resource + " to: " + this.destination + " At: " + currentPosition.toString();
    }
}

package ece651.FactorySimulator.Resources;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path.Path;
import ece651.FactorySimulator.Board.PathFinder;
import ece651.FactorySimulator.Board.SimulationBoard;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.TimeStamp.ISteppable;

import java.util.Objects;

public class ResourcePipe implements ISteppable {
    @JsonProperty("path")
    private Path path;

    @JsonProperty("length")
    private int pipeLength = 0;

    @JsonProperty("latency")
    private int pipeLatency = 0;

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

    @JsonIgnore
    private FactorySimulationData data;

    public ResourcePipe() {}

    public ResourcePipe(Request request, Coordinate startPoint, Coordinate endPoint, FactorySimulationData data) {
        SimulationBoard simulationBoard = data.getSimulationBoard();
        this.path = PathFinder.findShortestPath(simulationBoard, startPoint, endPoint);
        this.pipeLength = path.getPathLength();
        this.pipeLatency = pipeLength + 1;
        this.currentPosition = path.getStartPoint();
        this.destination = request.getSourceFactoryName();
        this.resource = request.getRecipeName();
        this.data = data;
    }

    /**
     * Set the data when rebuilding the ResourcePipe.
     * @param data the FactorySimulationData object to set
     */
    public void setData(FactorySimulationData data) {
        this.data = data;
    }

    @Override
    @JsonIgnore
    public String getName() {
        return this.toString();
    }

    @Override
    public void pushPipe(int GLOBAL_TIME) {
        if (this.CURRENT_TIME == GLOBAL_TIME) {
            return;
        }
        this.status = PipeStatus.IN_PROGRESS;
        if (this.pipeLatency > 0) {
            this.pipeLatency--;
            if (this.path != null && this.pipeLatency > 0) {
                this.currentPosition = this.path.getPath().get(this.pipeLength - this.pipeLatency);
            }
        }
        if (this.pipeLatency == 0) {
            if (this.path != null) {
                this.currentPosition = this.path.getEndPoint();
            }
            this.status = PipeStatus.ARRIVED;

            // 获取目标 Building 并将资源添加到其中
            data.getExactBuilding(this.destination).addResource(this.resource);
            data.removeResourcePipe(this);
        }
        this.CURRENT_TIME = GLOBAL_TIME;
    }

    @Override
    public void stopObserving() {
        if (this.pipeLatency == 0) {
            data.getSequenceStepper().detach(this);
        }
    }

    public PipeStatus getStatus() {
        return status;
    }

    public String getResource() {
        return resource;
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        ResourcePipe that = (ResourcePipe) object;
        return pipeLength == that.pipeLength && pipeLatency == that.pipeLatency && CURRENT_TIME == that.CURRENT_TIME && Objects.equals(path, that.path) && Objects.equals(currentPosition, that.currentPosition) && Objects.equals(destination, that.destination) && Objects.equals(resource, that.resource) && status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(path, pipeLength, pipeLatency, currentPosition, destination, resource, status, CURRENT_TIME);
    }

    @Override
    public String toString() {
        return "Pipe for " + this.resource + " to: " + this.destination + " At: " + currentPosition.toString();
    }
}

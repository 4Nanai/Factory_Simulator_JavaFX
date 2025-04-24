package ece651.FactorySimulator.Board.Path;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path.Routes.RouteConstructionCompleteListener;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Interfaces.IPhantom;
import ece651.FactorySimulator.TimeStamp.ISteppable;

import java.util.UUID;

public class PhantomPath extends Path implements RouteConstructionCompleteListener, IPhantom, ISteppable {
    @JsonProperty("construction_spot")
    private Coordinate constructionSpot;
    @JsonProperty("remain_length")
    private int remainLength;
    @JsonProperty("path_uuid")
    private String uuid;
    @JsonIgnore
    FactorySimulationData data;

    public PhantomPath() {
        super();
    }

    public PhantomPath(Path path, FactorySimulationData data) {
        super();
        this.startPoint = path.startPoint;
        this.endPoint = path.endPoint;
        this.path = path.path;
        this.constructionSpot = this.path.get(0);
        this.uuid = UUID.randomUUID().toString();
        this.data = data;
    }


    /**
     * This method is called when the route construction is complete.
     */
    @Override
    public void onRouteConstructionComplete() {

    }

    @Override
    public void sendConstructionRequest() {

    }

    @Override
    public String getName() {
        return "";
    }

    @Override
    public void stopObserving() {

    }
}

package ece651.FactorySimulator.Requests;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Path.Routes.RouteConstructionCompleteListener;
import ece651.FactorySimulator.Buildings.TileUIRefreshListener;
import ece651.FactorySimulator.FactorySimulationData;

public class RouteConstructionRequest extends Request {
    @JsonIgnore
    private RouteConstructionCompleteListener routeListener;

    @JsonIgnore
    private TileUIRefreshListener uiRefreshListener;
    @JsonProperty("path_uuid")
    private String uuid;

    public RouteConstructionRequest() {
        super();
    }

    public RouteConstructionRequest(String recipe,
                                    String source,
                                    String target,
                                    int latency,
                                    FactorySimulationData data,
                                    RouteConstructionCompleteListener listener,
                                    String uuid) {
        super(recipe, source, target, latency, data);
        this.routeListener = listener;
        this.uuid = uuid;
    }

    @JsonIgnore
    public void setRouteListener(RouteConstructionCompleteListener listener) {
        this.routeListener = listener;
    }

    @JsonIgnore
    public void setUiRefreshListener(TileUIRefreshListener uiRefreshListener) {
        this.uiRefreshListener = uiRefreshListener;
    }

    public void notifyListener() {
        routeListener.onRouteConstructionComplete();
    }

    public String getUUID() {
        return uuid;
    }
}

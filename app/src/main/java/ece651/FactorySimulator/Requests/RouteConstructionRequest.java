package ece651.FactorySimulator.Requests;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Board.Path.Routes.RouteConstructionRequestCompletedListener;
import ece651.FactorySimulator.FactorySimulationData;

public class RouteConstructionRequest extends Request {
    @JsonProperty("route_construction")
    private boolean isRouteConstruction = true;

    @JsonIgnore
    private RouteConstructionRequestCompletedListener routeRequestListener;

    public RouteConstructionRequest() {
        super();
    }

    public RouteConstructionRequest(String recipe,
                                    String uuid,
                                    String target,
                                    int latency,
                                    FactorySimulationData data) {
        super(recipe, uuid, target, latency, data);
    }

    public void setRouteRequestListener(RouteConstructionRequestCompletedListener routeRequestListener) {
        this.routeRequestListener = routeRequestListener;
    }

    public void notifyRouteRequestListener() { // 订单只需要回调通知就行，剩下的都由PhantomPath来完成
        routeRequestListener.onRouteConstructionRequestCompleted(this);
    }
}

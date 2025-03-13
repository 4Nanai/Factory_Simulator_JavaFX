package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.UserRequest;

import java.util.List;
import java.util.Map;

public class RequestBuilder extends DataBuilder {
    public RequestBuilder(FactorySimulationData data) {
        super(data);
    }

    @Override
    public void build() {
        List<Request> requests = data.getRequests();
        Map<String, Building> buildingMap = data.getBuildingMap();
        Map<Integer, Request> requestMap = data.getRequestMap();
        for (Request request : requests) {
            String target = request.getTargetFactoryName();
            if (!buildingMap.containsKey(target)) throw new IllegalArgumentException("Request build error: Target Building not exists");
            else buildingMap.get(target).addPendingRequest(request.getUid());
            if (request.getSourceFactoryName() != null) requestMap.put(request.getUid(), request);
            else requestMap.put(request.getUid(), new UserRequest(request));

        }
    }
}

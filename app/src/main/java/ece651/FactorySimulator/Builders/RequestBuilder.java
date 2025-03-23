package ece651.FactorySimulator.Builders;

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
        Map<Integer, Request> requestMap = data.getRequestMap();
        for (int i = 0; i < requests.size(); i++) {
            Request request = requests.get(i);
            if (request.getSourceFactoryName() == null) {
                request = new UserRequest(request);
                requests.set(i, request);
            }
            requestMap.put(request.getUid(), request);
        }
    }
}

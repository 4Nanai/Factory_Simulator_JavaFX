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
        for (Request request : requests) {
            Request requestObject;
            if (request.getSourceFactoryName() == null) {
                requestObject = new UserRequest(request);
            } else {
                requestObject = request;
            }
            requestMap.put(requestObject.getUid(), requestObject);
        }
    }
}

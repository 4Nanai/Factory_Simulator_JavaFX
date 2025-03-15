package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.RequestStatus;

import java.util.List;

public class Factory extends Building{

    public Factory(Building building, FactorySimulationData data) {
        super(building, data);
    }

    @Override
    public List<String> getMineName() {
        throw new UnsupportedOperationException("Call getMineName() on a Factory, which has no Mine");
    }

    @Override
    public void step(int currentTime) {
        // Factory step logic
        // Implement the factory step logic here
        HandlePendingRequests(RequestStatus.WAITING); // Pull all requests and set the status to WAITING
        // Select a source first according to the source selection policy

    }


}

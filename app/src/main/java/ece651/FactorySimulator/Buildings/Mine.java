package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.Events.IEventProducer;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;
import ece651.FactorySimulator.Types.Type;

public class Mine extends Building{

    public Mine(Building building, FactorySimulationData data, IEventProducer eventProducer) {
        super(building, data, eventProducer);
    }

    @Override
    public Type getType() {
        throw new UnsupportedOperationException("Call getType on a Mine, which has no Type");
    }

    /**
     * Mine step for FIFO (default) policy
     */
    @Override
    public void workWork() {
        // Get global time
        int globalTime = data.getSequenceStepper().getTimestamp();

        if (isBusy) {
            // work on the current request
            processRequest(getRequest(workingRequest.get(0)), globalTime); // process the request
            return;
        }
        // Mine is not busy
        if (!waitingRequest.isEmpty()) { // if waiting list is not empty
            this.isBusy = true; // set Mine status to busy
            Request request = applyRecipeSelectionPolicy();
            checkReadyRequestExist(request);
            processRequest(request, globalTime); // process the request
        }
    }

    @Override
    public void handlePendingRequest() {
        // Handle incoming Requests
        int pendingSize = this.pendingRequest.size();
        for (int i = 0; i < pendingSize; i++) {
            // Remove the first element from pendingRequest and set its status
            Request request = getRequest(this.pendingRequest.remove(0));
            request.setStatus(RequestStatus.READY);
            // Add the request to the waitingRequest list
            waitingRequest.add(request.getUid());
        }
    }

    @Override
    protected Request applyRecipeSelectionPolicy() {
        return getRequest(waitingRequest.get(0));
    }

    @Override
    protected void callUpstreamToWork() {
        // No upstream work for Mine
    }

    @Override
    protected void callUpstreamToDeliverResources() {
        // No upstream delivery for Mine
    }

    @Override
    protected void ingredientAssignment(Request request) {
        // No distribution for Mine
    }
}

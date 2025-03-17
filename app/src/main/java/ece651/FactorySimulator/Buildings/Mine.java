package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.RequestStatus;
import ece651.FactorySimulator.Types.Type;

public class Mine extends Building{

    public Mine(Building building, FactorySimulationData data) {
        super(building, data);
    }

    @Override
    public Type getType() {
        throw new UnsupportedOperationException("Call getType on a Mine, which has no Type");
    }

    /**
     * Mine step for FIFO (default) policy
     */
    @Override
    public void workWork(int globalTime) {
        if (isBusy) {
            processRequest(globalTime);
            return;
        }
        // Mine is not busy
        if (!waitingRequest.isEmpty()) { // if waiting list is not empty
            selectRequest();
            this.isBusy = true; // set Mine status to busy
            processRequest(globalTime);
        }
    }

    // Select request based on Policy (Currently using FIFO as Default)
    private void selectRequest() {
        int uid = waitingRequest.remove(0);
        workingRequest.add(uid); // add FIFO request to working list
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
}

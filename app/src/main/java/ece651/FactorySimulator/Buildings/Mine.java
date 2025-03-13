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
     * @param currentTime current time used for Debug/Log/Verbosity
     */
    @Override
    public void step(int currentTime) {
        if (isBusy) {
            processRequest();
            return;
        }
        // Mine is not busy
        handleRequestLists();
        if (!waitingRequest.isEmpty()) { // if waiting list is not empty
            int uid = waitingRequest.remove(0);
            workingRequest.add(uid); // add FIFO request to working list
            this.isBusy = true; // set Mine status to busy
            processRequest();
        }
    }

    private void handleRequestLists() {
        int pendingListSize = pendingRequest.size();
        for (int i = 0; i < pendingListSize; i++) {
            Integer uid = pendingRequest.get(0);
            getRequest(uid).setStatus(RequestStatus.READY); // set all pending request to READY status
            waitingRequest.add(uid); // add all READY request to waitingRequest
            pendingRequest.remove(uid); // remove all READY request from pendingRequest
        }
    }

    private void processRequest() {
        Request request = getRequest(workingRequest.get(0));
        // Just used for debug: confirm Mines contains Recipe
        String recipeName = request.getRecipeName();

        // Checking latency: if 0, remove request and deliver to source factory
        if (request.processRequest() == 0) {
            // remove Request from both Building and Simulation Data
            workingRequest.remove((Integer) (request.getUid()));
            data.removeRequest(request.getUid());

            // deliver resource to source factory
            Building sourceFactory = data.getExactBuilding(request.getSourceFactoryName());
            sourceFactory.addResource(recipeName);

            // set Mine status to vacant
            this.isBusy = false;
        }
    }
}

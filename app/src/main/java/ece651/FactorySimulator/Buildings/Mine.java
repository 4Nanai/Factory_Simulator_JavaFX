package ece651.FactorySimulator.Buildings;

import ece651.FactorySimulator.FactorySimulationData;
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
        HandleReceivedRequests(RequestStatus.READY); // Pull all requests and set the status to READY
        if (!waitingRequest.isEmpty()) { // if waiting list is not empty
            selectRequest();
            this.isBusy = true; // set Mine status to busy
            processRequest();
        }
    }

    // Select request based on Policy (Currently using FIFO as Default)
    private void selectRequest() {
        int uid = waitingRequest.remove(0);
        workingRequest.add(uid); // add FIFO request to working list
    }
}

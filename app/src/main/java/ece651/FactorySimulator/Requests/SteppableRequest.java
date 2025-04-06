package ece651.FactorySimulator.Requests;

import ece651.FactorySimulator.Board.Coordinate;
import ece651.FactorySimulator.Board.Path;
import ece651.FactorySimulator.Board.PathFinder;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.TimeStamp.ISteppable;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;

public class SteppableRequest extends Request implements ISteppable {
    private Path orderPath;

    private int deliverLatency = 0;

    public SteppableRequest() {
        super();
    }

    public SteppableRequest(String recipe, String source, String target, int latency, FactorySimulationData data, Coordinate sourceCoordinate, Coordinate targetCoordinate) {
        super(recipe, source, target, latency, data);
        SequenceStepper sequenceStepper = data.getSequenceStepper();
        sequenceStepper.attach(this);
        orderPath = PathFinder.findShortestPath(data.getSimulationBoard(), sourceCoordinate, targetCoordinate);
        deliverLatency = orderPath.getPathLength();
    }

    public Path getOrderPath() {
        return orderPath;
    }

    public int getDeliverLatency() {
        return deliverLatency;
    }

    @Override
    public String getName() {
        return String.valueOf(uid);
    }

    @Override
    public void deliverResource() {

    }

    @Override
    public void resetDeliverable() {

    }
}

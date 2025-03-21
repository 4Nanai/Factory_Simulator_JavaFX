package ece651.FactorySimulator.TimeStamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

/**
 * The SequenceStepper class manages a list of stepable objects.
 * It maintains a timestamp and allows stepping through all attached stepable objects.
 */
public class SequenceStepper {
    @JsonProperty("timestamp")
    private int timestamp;

    @JsonIgnore
    private final List<ISteppable> steppables;

    /**
     * Constructs a new SequenceStepper with an initial timestamp of 0 and an empty list of stepables.
     */
    public SequenceStepper() {
        timestamp = 0;
        steppables = new ArrayList<>();
    }

    public void stepTo(int target) {
        while (timestamp < target) {
            step();
        }
    }

    /**
     * Step all listener one time ahead.
     */
    public void step() {
        ++timestamp;
        for (ISteppable steppable : steppables) {
            steppable.handlePendingRequest();
        }
        for (ISteppable steppable : steppables) {
            steppable.workWork();
        }
        for (ISteppable steppable : steppables) {
            steppable.deliverResource();
        }
    }

    /**
     * Returns the current timestamp.
     *
     * @return the current timestamp
     */
    public int getTimestamp() {
        return timestamp;
    }

    /**
     * Attaches a new stepable object to the list of stepables.
     *
     * @param steppable the stepable object to attach
     */
    public void attach(ISteppable steppable) {
        steppables.add(steppable);
    }

    public void attach(List<ISteppable> steppable) {
        steppables.addAll(steppable);
    }

    /**
     * Detaches a stepable object from the list of stepables.
     * Precondition: stepable should be in stepables
     * Postcondition: remove stepable from stepables
     *
     * @param stepable the stepable object to detach
     */
    public void detach(ISteppable stepable) {
        steppables.remove(stepable);
    }

    public void detach(List<ISteppable> stepable) {
        steppables.removeAll(stepable);
    }
}
package ece651.FactorySimulator.TimeStamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Interfaces.IPhantom;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The SequenceStepper class manages a list of stepable objects.
 * It maintains a timestamp and allows stepping through all attached stepable objects.
 */
public class SequenceStepper {
    @JsonProperty("timestamp")
    private int timestamp;

    @JsonProperty("observers")
    private final List<String> steppablesName;

    @JsonIgnore
    private final List<ISteppable> steppables;

    /**
     * Constructs a new SequenceStepper with an initial timestamp of 0 and an empty list of stepables.
     */
    public SequenceStepper() {
        timestamp = 0;
        steppablesName = new ArrayList<>();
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
        for (ISteppable steppable : new ArrayList<>(steppables)) {
            steppable.workWork(timestamp);
        }
        for (ISteppable iSteppable : new ArrayList<>(steppables)) {
            iSteppable.deliverResource(timestamp);
        }
        for (ISteppable steppable : new ArrayList<>(steppables)) {
            steppable.resetDeliverable();
        }
        for (ISteppable steppable : new ArrayList<>(steppables)) {
            steppable.pushPipe(timestamp);
        }
        for (ISteppable steppable : new ArrayList<>(steppables)) {
            steppable.stopObserving();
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

    public List<String> getSteppablesName() {
        return steppablesName;
    }

    /**
     * Attaches a new stepable object to the list of stepables.
     *
     * @param steppable the stepable object to attach
     */
    public void attach(ISteppable steppable) {
        if (!steppables.contains(steppable)) {
            if (steppable instanceof Building) steppablesName.add(steppable.getName());
            steppables.add(steppable);
        }
    }

    public void attach(List<ISteppable> steppable) {
        for (ISteppable s : steppable) {
            attach(s);
        }
    }

    public void restoreSteppables(List<ISteppable> steppables) {
        this.steppables.clear();
        this.steppables.addAll(steppables);
    }

    /**
     * Detaches a stepable object from the list of stepables.
     * Pre-condition: stepable should be in stepables
     * Post-condition: remove stepable from stepables
     *
     * @param stepable the stepable object to detach
     */
    public void detach(ISteppable stepable) {
        steppablesName.remove(stepable.getName());
        steppables.remove(stepable);
    }

    public void detach(List<ISteppable> stepable) {
        for (ISteppable s : stepable) {
            detach(s);
        }
    }

    public boolean hasUncompletedPhantom() {
        for (ISteppable steppable : steppables) {
            if (steppable instanceof IPhantom) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SequenceStepper stepper = (SequenceStepper) o;
        if (timestamp != stepper.timestamp) return false;
        if (!steppablesName.equals(stepper.steppablesName)) return false;
        return steppables.equals(stepper.steppables);
    }

    @Override
    public int hashCode() {
        return Objects.hash(timestamp, steppablesName, steppables);
    }
}
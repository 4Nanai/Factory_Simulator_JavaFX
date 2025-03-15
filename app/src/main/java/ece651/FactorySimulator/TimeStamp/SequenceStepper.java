package ece651.FactorySimulator.TimeStamp;

import java.util.ArrayList;
import java.util.List;

/**
 * The SequenceStepper class implements the IStepable interface and manages a list of stepable objects.
 * It maintains a timestamp and allows stepping through all attached stepable objects.
 */
public class SequenceStepper implements IStepable {
    private static SequenceStepper sequenceStepper;
    private static int timeStamp = 0;
    private final List<IStepable> stepables = new ArrayList<>();

    /**
     * Constructs a new SequenceStepper with an initial timestamp of 0 and an empty list of stepables.
     */
    private SequenceStepper() {
    }

    public static synchronized SequenceStepper getInstance() {
        if (sequenceStepper == null) {
            sequenceStepper = new SequenceStepper();
        }
        return sequenceStepper;
    }

    /**
     * Step all listener stepNum times
     * @param stepNum step time
     */
    @Override
    public void step(int stepNum) {
        for (int i = 0; i < stepNum; i++) {
            step();
            for (IStepable stepable : stepables) {
                stepable.step(timeStamp);
            }
        }
    }

    /**
     * Increments the timeStamp by one.
     */
    private void step() {
        timeStamp++;
    }

    /**
     * Returns the current timestamp.
     *
     * @return the current timestamp
     */
    public int getTimeStamp() {
        return timeStamp;
    }

    /**
     * Attaches a new stepable object to the list of stepables.
     *
     * @param stepable the stepable object to attach
     */
    public void attach(IStepable stepable) {
        stepables.add(stepable);
    }

    public void attach(List<IStepable> stepable) {
        stepables.addAll(stepable);
    }

    /**
     * Detaches a stepable object from the list of stepables.
     * Precondition: stepable should be in stepables
     * Postcondition: remove stepable from stepables
     *
     * @param stepable the stepable object to detach
     */
    public void detach(IStepable stepable) {
        stepables.remove(stepable);
    }

    public void detach(List<IStepable> stepable) {
        stepables.removeAll(stepable);
    }
}
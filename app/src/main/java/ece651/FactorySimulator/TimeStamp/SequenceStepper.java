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
     * Increments the timeStamp by one.
     */
    @Override
    public void step() {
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

    /**
     * Detaches a stepable object from the list of stepables.
     *
     * @param stepable the stepable object to detach
     */
    public void detach(IStepable stepable) {
        stepables.remove(stepable);
    }

    /**
     * Steps through the specified number of steps, incrementing the timestamp and stepping through all attached stepables.
     *
     * @param steps the number of steps to perform
     */
    public void stepAll(int steps) {
        for (int i = 0; i < steps; i++) {
            step();
            for (IStepable stepable : stepables) {
                stepable.step();
            }
        }
    }
}
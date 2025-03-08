package ece651.FactorySimulator.TimeStamp;

import java.util.ArrayList;
import java.util.List;

public class SequenceStepper implements IStepable{
    private int timeStamp;
    private final List<IStepable> stepables;

    public SequenceStepper() {
        this.timeStamp = 0;
        this.stepables = new ArrayList<>();
    }

    @Override
    public void step() {
        timeStamp++;
    }

    public int getTimeStamp() {
        return timeStamp;
    }

    public void attach(IStepable stepable) {
        stepables.add(stepable);
    }

    public void detach(IStepable stepable) {
        stepables.remove(stepable);
    }

    public void stepAll(int steps) {
        for (int i = 0; i < steps; i++) {
            step();
            for (IStepable stepable : stepables) {
                stepable.step();
            }
        }
    }
}

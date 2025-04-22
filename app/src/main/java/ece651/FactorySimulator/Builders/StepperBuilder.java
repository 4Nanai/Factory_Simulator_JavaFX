package ece651.FactorySimulator.Builders;

import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Resources.ResourcePipe;
import ece651.FactorySimulator.TimeStamp.ISteppable;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;

import java.util.ArrayList;
import java.util.List;

public class StepperBuilder extends DataBuilder {
    public StepperBuilder(FactorySimulationData data) {
        super(data);
    }

    /**
     * Reconstructs the steppers with the correct data.
     */
    @Override
    public void build() {
        // Reconstruct steppers with FactorySimulationData
        SequenceStepper stepper = data.getSequenceStepper();
        List<String> steppablesName = stepper.getSteppablesName();
        List<ISteppable> steppables = new ArrayList<>();
        for (String name : steppablesName) {
            if (data.getBuildingMap().containsKey(name)) {
                ISteppable steppable = data.getExactBuilding(name);
                steppables.add(steppable);
            }
        }
        List<ResourcePipe> pipes = data.getResourcePipes();
        pipes.forEach(pipe -> pipe.setData(data));
        steppables.addAll(pipes);
        stepper.restoreSteppables(steppables);
    }
}

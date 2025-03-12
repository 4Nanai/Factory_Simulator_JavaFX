package ece651.FactorySimulator.TimeStamp;

import ece651.FactorySimulator.Buildings.Building;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SequenceStepperTest {
    @Test
    void testStep() {
        SequenceStepper sequenceStepper = SequenceStepper.getInstance();
        int currentTimeStamp = sequenceStepper.getTimeStamp();
        sequenceStepper.step();
        assertEquals(currentTimeStamp + 1, sequenceStepper.getTimeStamp());
    }

    @Test
    void testMockObserver() {
        IStepable mockBuilding = mock(IStepable.class);
        SequenceStepper sequenceStepper = SequenceStepper.getInstance();
        sequenceStepper.attach(mockBuilding);

        sequenceStepper.stepAll(1);
        verify(mockBuilding, times(1)).step();
        sequenceStepper.detach(mockBuilding);
        sequenceStepper.stepAll(1);
        verify(mockBuilding, times(1)).step();
    }

    @Test
    void testRealBuilding() {
        Building building = new Building();
        SequenceStepper sequenceStepper = SequenceStepper.getInstance();
        sequenceStepper.attach(building);
        sequenceStepper.stepAll(1);
        assertEquals(1, building.stepCount);
    }
}
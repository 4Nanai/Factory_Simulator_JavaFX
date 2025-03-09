package ece651.FactorySimulator.TimeStamp;

import ece651.FactorySimulator.Buildings.Building;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SequenceStepperTest {
    @Test
    void testStep() {
        SequenceStepper sequenceStepper = new SequenceStepper();
        assertEquals(0, sequenceStepper.getTimeStamp());
        sequenceStepper.step();
        assertEquals(1, sequenceStepper.getTimeStamp());
    }

    @Test
    void testMockObserver() {
        IStepable mockBuilding = mock(IStepable.class);
        SequenceStepper sequenceStepper = new SequenceStepper();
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
        SequenceStepper sequenceStepper = new SequenceStepper();
        sequenceStepper.attach(building);
        sequenceStepper.stepAll(1);
        assertEquals(1, building.stepCount);
    }
}
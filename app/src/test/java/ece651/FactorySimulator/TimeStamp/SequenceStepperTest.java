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
        sequenceStepper.step(1);
        assertEquals(currentTimeStamp + 1, sequenceStepper.getTimeStamp());
    }

    @Test
    void testMockObserver() {
        IStepable mockBuilding = mock(IStepable.class);
        SequenceStepper sequenceStepper = SequenceStepper.getInstance();
        sequenceStepper.attach(mockBuilding);

        sequenceStepper.step(1);
        verify(mockBuilding, times(1)).step(anyInt());
        sequenceStepper.detach(mockBuilding);
        sequenceStepper.step(1);
        verify(mockBuilding, times(1)).step(anyInt());
    }

    @Test
    void testRealBuilding() {
        Building building = new Building();
        SequenceStepper sequenceStepper = SequenceStepper.getInstance();
        sequenceStepper.attach(building);
        assertThrows(UnsupportedOperationException.class, () -> sequenceStepper.step(1));
        assertEquals(1, building.stepCount);
    }
}
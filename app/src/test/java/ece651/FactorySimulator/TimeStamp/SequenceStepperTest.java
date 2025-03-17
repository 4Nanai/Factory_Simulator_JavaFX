package ece651.FactorySimulator.TimeStamp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SequenceStepperTest {
    SequenceStepper sequenceStepper;

    @BeforeEach
    void setUp() {
        sequenceStepper = new SequenceStepper();
    }


    @Test
    void testStep() {
        int currentTimeStamp = sequenceStepper.getTimestamp();
        sequenceStepper.step();
        assertEquals(currentTimeStamp + 1, sequenceStepper.getTimestamp());
    }

    @Test
    void testMockObserver() {
        ISteppable mockBuilding = mock(ISteppable.class);
        sequenceStepper.attach(mockBuilding);

        sequenceStepper.step();
        verify(mockBuilding, times(1)).handlePendingRequest();
        sequenceStepper.detach(mockBuilding);
        sequenceStepper.step();
        verify(mockBuilding, times(1)).handlePendingRequest();
    }
}

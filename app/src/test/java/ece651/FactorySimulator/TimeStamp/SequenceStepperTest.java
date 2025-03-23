package ece651.FactorySimulator.TimeStamp;

import ece651.FactorySimulator.Builders.DataBuilder;
import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.FactorySimulationDataTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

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

    @Test
    void testAttachAndDetach() throws IOException {
        FactorySimulationData data = FactorySimulationDataTest.loadJsonToData(FactorySimulationDataTest.doors1);
        DataBuilder db = new DataBuilder(data);
        db.build();
        SequenceStepper stepper = data.getSequenceStepper();
        Building W = data.getExactBuilding("W");
        Building D = data.getExactBuilding("D");
        stepper.attach(List.of(W, D));
        List<String> steppablesName = stepper.getSteppablesName();
        assertTrue(steppablesName.contains("W"));
        assertTrue(steppablesName.contains("D"));
        stepper.detach(List.of(W, D));
        assertFalse(steppablesName.contains("W"));
        assertFalse(steppablesName.contains("D"));
    }

    @Test
    void testEquals() {
        SequenceStepper stepper = new SequenceStepper();
        SequenceStepper stepper2 = new SequenceStepper();
        assertEquals(stepper, stepper2);
        stepper.stepTo(2);
        stepper2.stepTo(2);
        assertEquals(stepper, stepper2);
        stepper.stepTo(3);
        assertNotEquals(stepper, stepper2);
        assertFalse(stepper2.equals(null));
        assertFalse(stepper2.equals(new Object()));
    }
}

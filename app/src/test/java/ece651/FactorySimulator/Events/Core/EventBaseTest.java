package ece651.FactorySimulator.Events.Core;

import ece651.FactorySimulator.Buildings.Building;
import ece651.FactorySimulator.Events.EventQueue;
import ece651.FactorySimulator.Events.IEventVisitor;
import ece651.FactorySimulator.FactorySimulationData;
import ece651.FactorySimulator.Requests.Request;
import ece651.FactorySimulator.Requests.UserRequest;
import ece651.FactorySimulator.TestUtility;
import ece651.FactorySimulator.TimeStamp.SequenceStepper;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;

class EventBaseTest {
    @Test
    void testIngredientEvent() throws IOException {
        EventQueue eventQueue = new EventQueue();
        FactorySimulationData data = TestUtility.getBuiltData(TestUtility.doors1, eventQueue);
        Building D = data.getExactBuilding("D");
        Request request = new UserRequest("door", "D", 12, data);
        data.addRequestToPendingList(request);
        SequenceStepper stepper = data.getSequenceStepper();
        stepper.attach(D);
        stepper.stepTo(3);
        while (eventQueue.hasAny()) {
            EventBase event = eventQueue.get();
            System.out.println(event);
        }
    }

    @Test
    void eventBaseAcceptVisitorNull() {
        EventBase event = new EventBase() {
            @Override
            public int getVerbosity() {
                return 0;
            }

            @Override
            public void accept(IEventVisitor visitor) {
                // No operation
            }
        };

        assertDoesNotThrow(() -> event.accept(null));
    }

    @Test
    void testEventBaseAcceptVisitor() {
        EventBase eventBase = new EventBase() {
            @Override
            public void accept(IEventVisitor visitor) {

            }

            @Override
            public int getVerbosity() {
                return 0;
            }
        };
        IEventVisitor visitor = mock(IEventVisitor.class);
        eventBase.accept(visitor);
    }
}
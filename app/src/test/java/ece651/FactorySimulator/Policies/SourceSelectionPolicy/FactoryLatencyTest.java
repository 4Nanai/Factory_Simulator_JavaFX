package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import ece651.FactorySimulator.Buildings.Building;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FactoryLatencyTest {
    @Test
    void factoryLatencyEqualsSameObject() {
        UniqueFactory factory = new UniqueFactory(1, new Building());
        FactoryLatency latency = new FactoryLatency(factory, 10);

        assertEquals(latency, latency);
    }

    @Test
    void factoryLatencyEqualsDifferentObjectSameValues() {
        UniqueFactory factory1 = new UniqueFactory(1, new Building());
        UniqueFactory factory2 = new UniqueFactory(1, new Building());
        FactoryLatency latency1 = new FactoryLatency(factory1, 10);
        FactoryLatency latency2 = new FactoryLatency(factory2, 10);

        assertEquals(latency1, latency2);
    }

    @Test
    void factoryLatencyNotEqualsDifferentFactories() {
        UniqueFactory factory1 = new UniqueFactory(1, new Building());
        UniqueFactory factory2 = new UniqueFactory(2, null);
        FactoryLatency latency1 = new FactoryLatency(factory1, 10);
        FactoryLatency latency2 = new FactoryLatency(factory2, 10);

        assertNotEquals(latency1, latency2);
    }

    @Test
    void factoryLatencyNotEqualsDifferentLatencies() {
        UniqueFactory factory = new UniqueFactory(1, new Building());
        FactoryLatency latency1 = new FactoryLatency(factory, 10);
        FactoryLatency latency2 = new FactoryLatency(factory, 20);

        assertNotEquals(latency1, latency2);
    }

    @Test
    void factoryLatencyNotEqualsNull() {
        UniqueFactory factory = new UniqueFactory(1, new Building());
        FactoryLatency latency = new FactoryLatency(factory, 10);

        assertNotEquals(latency, null);
    }

    @Test
    void factoryLatencyNotEqualsDifferentClass() {
        UniqueFactory factory = new UniqueFactory(1, new Building());
        FactoryLatency latency = new FactoryLatency(factory, 10);

        assertNotEquals(latency, "some string");
    }

    @Test
    void factoryLatencyHashCodeSameValues() {
        UniqueFactory factory1 = new UniqueFactory(1, new Building());
        UniqueFactory factory2 = new UniqueFactory(1, new Building());
        FactoryLatency latency1 = new FactoryLatency(factory1, 10);
        FactoryLatency latency2 = new FactoryLatency(factory2, 10);

        assertEquals(latency1.hashCode(), latency2.hashCode());
    }

    @Test
    void factoryLatencyHashCodeDifferentValues() {
        UniqueFactory factory1 = new UniqueFactory(1, new Building());
        UniqueFactory factory2 = new UniqueFactory(2, new Building());
        FactoryLatency latency1 = new FactoryLatency(factory1, 10);
        FactoryLatency latency2 = new FactoryLatency(factory2, 20);

        assertNotEquals(latency1.hashCode(), latency2.hashCode());
    }
}
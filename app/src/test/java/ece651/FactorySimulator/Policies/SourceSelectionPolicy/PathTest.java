package ece651.FactorySimulator.Policies.SourceSelectionPolicy;

import ece651.FactorySimulator.Buildings.Building;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PathTest {
    @Test
    void pathEqualsSameObject() {
        UniqueFactory factory = new UniqueFactory(1, new Building());
        Path path = new Path(factory);

        assertEquals(path, path);
    }

    @Test
    void pathEqualsDifferentObjectSameValues() {
        UniqueFactory factory1 = new UniqueFactory(1, new Building());
        UniqueFactory factory2 = new UniqueFactory(1, new Building());
        Path path1 = new Path(factory1);
        Path path2 = new Path(factory2);

        assertEquals(path1, path2);
    }

    @Test
    void pathNotEqualsDifferentFactories() {
        UniqueFactory factory1 = new UniqueFactory(1, new Building());
        UniqueFactory factory2 = new UniqueFactory(2, null);
        Path path1 = new Path(factory1);
        Path path2 = new Path(factory2);

        assertNotEquals(path1, path2);
    }

    @Test
    void pathNotEqualsNull() {
        UniqueFactory factory = new UniqueFactory(1, new Building());
        Path path = new Path(factory);

        assertNotEquals(path, null);
    }

    @Test
    void pathNotEqualsDifferentClass() {
        UniqueFactory factory = new UniqueFactory(1, new Building());
        Path path = new Path(factory);

        assertNotEquals(path, "some string");
    }

    @Test
    void pathHashCodeSameValues() {
        UniqueFactory factory1 = new UniqueFactory(1, new Building());
        UniqueFactory factory2 = new UniqueFactory(1, new Building());
        Path path1 = new Path(factory1);
        Path path2 = new Path(factory2);

        assertEquals(path1.hashCode(), path2.hashCode());
    }

    @Test
    void pathHashCodeDifferentValues() {
        UniqueFactory factory1 = new UniqueFactory(1, new Building());
        UniqueFactory factory2 = new UniqueFactory(2, new Building());
        Path path1 = new Path(factory1);
        Path path2 = new Path(factory2);

        assertNotEquals(path1.hashCode(), path2.hashCode());
    }
}
package ece651.FactorySimulator.Buildings.Info;

import ece651.FactorySimulator.Types.Info.MineInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MineInfoTest {

    @Test
    void testEquals() {
        MineInfo mine1 = new MineInfo();
        MineInfo mine2 = new MineInfo();
        MineInfo mine3 = new MineInfo();

        mine3.getMines().add("Mine1");
        assertEquals(mine1, mine1);
        assertEquals(mine1, mine2);
        assertEquals(mine2, mine1);
        assertEquals(mine1, mine2);
        assertNotEquals(mine2, mine3);
        assertNotEquals(mine1, mine3);

        assertNotEquals(mine1, null);

        assertNotEquals(mine1, new Object());
    }

    @Test
    void testHashCode() {
        MineInfo mine1 = new MineInfo();
        MineInfo mine2 = new MineInfo();
        MineInfo mine3 = new MineInfo();

        mine3.getMines().add("Mine1");

        assertEquals(mine1.hashCode(), mine2.hashCode());

        assertNotEquals(mine1.hashCode(), mine3.hashCode());
    }
}
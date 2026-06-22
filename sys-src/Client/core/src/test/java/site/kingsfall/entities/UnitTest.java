package site.kingsfall.entities;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UnitTest {
    @Test
    public void test() {
        Unit unit = new Unit(200, 100, 1);

        assertEquals(200, unit.renderX);
        assertEquals(200, unit.targetX);
        assertEquals(100, unit.renderY);
        assertEquals(100, unit.targetY);
    }
}

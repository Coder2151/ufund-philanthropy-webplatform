package cupboard.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Priority enum.
 */
class PriorityTest {

    @Test
    void testFromStringValid() {
        assertEquals(Priority.CRITICAL, Priority.fromString("CRITICAL"));
        assertEquals(Priority.CRITICAL, Priority.fromString("critical"));
        assertEquals(Priority.HIGH, Priority.fromString("HIGH"));
        assertEquals(Priority.HIGH, Priority.fromString("High"));
        assertEquals(Priority.MEDIUM, Priority.fromString("MEDIUM"));
        assertEquals(Priority.MEDIUM, Priority.fromString("medium"));
    }

    @Test
    void testFromStringInvalid() {
        assertEquals(Priority.MEDIUM, Priority.fromString("INVALID"));
        assertEquals(Priority.MEDIUM, Priority.fromString(""));
        assertEquals(Priority.MEDIUM, Priority.fromString("   "));
    }

    @Test
    void testFromStringNull() {
        assertEquals(Priority.MEDIUM, Priority.fromString(null));
    }

    @Test
    void testValues() {
        Priority[] values = Priority.values();
        assertEquals(3, values.length);
        assertEquals(Priority.CRITICAL, values[0]);
        assertEquals(Priority.HIGH, values[1]);
        assertEquals(Priority.MEDIUM, values[2]);
    }

    @Test
    void testValueOf() {
        assertEquals(Priority.CRITICAL, Priority.valueOf("CRITICAL"));
    }
}

package cupboard.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link Need} model class in the UFund cupboard system.
 * 
 * These tests verify that the Need class correctly handles field assignment,
 * data retrieval through getters, and proper value updates through setters.
 * 
 * The Need class represents a community item with a name, cost, quantity, and type.
 * 
 * @author Alan Wheeler
 * @version 1.0
 */
@Tag("Model-tier")
public class NeedTest {

    /**
     * Verifies that the all-argument constructor correctly assigns values
     * to all instance fields and that the getters return the same values.
     */
    @Test
    public void ctorAndGetters_work() {
        // Create an object with all fields set
        Need need = new Need("Blanket", 10.50, 5, "Clothing");

        // Verify each field was correctly assigned
        assertEquals("Blanket", need.getName());
        assertEquals(10.50, need.getCost(), 1e-9);
        assertEquals(5, need.getQuantity());
        assertEquals("Clothing", need.getType());
    }

    /**
     * Verifies that the no-argument constructor and setter methods
     * correctly allow data to be assigned and retrieved.
     */
    @Test
    public void noArgsCtor_thenSetters_work() {
        Need need = new Need();

        need.setName("Canned Beans");
        need.setCost(1.25);
        need.setQuantity(12);
        need.setType("Food");

        assertEquals("Canned Beans", need.getName());
        assertEquals(1.25, need.getCost(), 1e-9);
        assertEquals(12, need.getQuantity());
        assertEquals("Food", need.getType());
    }

    /**
     * Verifies that updating field values with the setter methods
     * correctly overwrites any previously assigned data.
     */
    @Test
    public void setters_replaceExistingValues() {
        Need need = new Need("Soap", 2.00, 3, "Hygiene");

        need.setName("Shampoo");
        need.setCost(3.75);
        need.setQuantity(7);
        need.setType("Personal Care");

        assertEquals("Shampoo", need.getName());
        assertEquals(3.75, need.getCost(), 1e-9);
        assertEquals(7, need.getQuantity());
        assertEquals("Personal Care", need.getType());
    }
}

package cupboard.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tests for the Need class.
 * 
 * These tests make sure the constructor, getters, and setters work correctly.
 */
@Tag("Model-tier")
public class NeedTest {

    /**
     * Checks that the all-args constructor sets each field correctly.
     */
    @Test
    public void ctorAndGetters_work() {
        // create an object with all fields
        Need need = new Need("Blanket", 10.50, 5, "Clothing");

        // check each field
        assertEquals("Blanket", need.getName());
        assertEquals(10.50, need.getCost(), 1e-9);
        assertEquals(5, need.getQuantity());
        assertEquals("Clothing", need.getType());
    }

    /**
     * Checks that using the no-argument constructor and setters works.
     */
    @Test
    public void noArgsCtor_thenSetters_work() {
        // start empty
        Need need = new Need();

        // set values
        need.setName("Canned Beans");
        need.setCost(1.25);
        need.setQuantity(12);
        need.setType("Food");

        // check they saved
        assertEquals("Canned Beans", need.getName());
        assertEquals(1.25, need.getCost(), 1e-9);
        assertEquals(12, need.getQuantity());
        assertEquals("Food", need.getType());
    }

    /**
     * Checks that calling setters replaces old values.
     */
    @Test
    public void setters_replaceExistingValues() {
        // start with some values
        Need need = new Need("Soap", 2.00, 3, "Hygiene");

        // change them
        need.setName("Shampoo");
        need.setCost(3.75);
        need.setQuantity(7);
        need.setType("Personal Care");

        // verify the updates
        assertEquals("Shampoo", need.getName());
        assertEquals(3.75, need.getCost(), 1e-9);
        assertEquals(7, need.getQuantity());
        assertEquals("Personal Care", need.getType());
    }
}


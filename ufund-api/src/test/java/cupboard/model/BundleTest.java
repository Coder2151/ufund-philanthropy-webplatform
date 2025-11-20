package cupboard.model;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Bundle model.
 */
class BundleTest {

    @Test
    void testConstructorAndGettersSetters() {
        // Setup
        Bundle bundle = new Bundle();
        String id = "b1";
        String name = "Test Bundle";
        String description = "A test bundle";
        int price = 100;
        Map<String, Integer> contents = Map.of("Milk", 2, "Bread", 1);

        // Execute
        bundle.setId(id);
        bundle.setName(name);
        bundle.setDescription(description);
        bundle.setPrice(price);
        bundle.setContents(contents);

        // Assert
        assertEquals(id, bundle.getId());
        assertEquals(name, bundle.getName());
        assertEquals(description, bundle.getDescription());
        assertEquals(price, bundle.getPrice());
        assertEquals(contents, bundle.getContents());
    }

    @Test
    void testSetPriceNegative() {
        // Setup
        Bundle bundle = new Bundle();
        
        // Execute
        bundle.setPrice(-50);

        // Assert
        assertEquals(-50, bundle.getPrice(), "Price should be set as is (validation is in Service)");
    }

    @Test
    void testDefaultContents() {
        // Setup
        Bundle bundle = new Bundle();

        // Assert
        assertNotNull(bundle.getContents());
        assertTrue(bundle.getContents().isEmpty());
    }
}

package cupboard.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import cupboard.model.Basket;
import cupboard.model.Need;
import cupboard.persistence.BasketFileDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("Integration")
class BasketServiceIntegrationTest {

    private BasketFileDAO dao;
    private NeedService needService;
    private BasketService service;
    private final String TEST_PATH = "target/test-data/baskets-integration.json";

    @BeforeEach
    void setUp() {
        // Use real DAO but mock NeedService since we're testing persistence
        // Ensure the integration test data file starts clean to avoid interference
        try {
            Path p = Path.of(TEST_PATH);
            if (Files.exists(p)) Files.delete(p);
        } catch (Exception ignored) {}

        dao = new BasketFileDAO(new ObjectMapper(), TEST_PATH);
        needService = Mockito.mock(NeedService.class);
        service = new BasketService(dao, needService);
    }

    @Test
    void persistence_surviveServiceRecreation() throws IOException {
        // Add an item to a basket
        Need n = new Need("water", 1.0, 5, "Food");
        when(needService.getNeed("water")).thenReturn(n);
        service.add("persisted", "water", 2);

        // Create a new service instance (simulates app restart)
        BasketService newService = new BasketService(dao, needService);

        // Verify basket survived
        Basket loaded = newService.get("persisted");
        assertNotNull(loaded);
        assertEquals(1, loaded.getItems().size());
        assertEquals("water", loaded.getItems().get(0).getName());
        assertEquals(2, loaded.getItems().get(0).getQuantity());
    }

    @Test
    void checkout_persistsEmptyBasket() throws IOException {
        // Setup basket with items
        Need n = new Need("water", 1.0, 5, "Food");
        when(needService.getNeed("water")).thenReturn(n);
        service.add("checkout", "water", 2);

        // Checkout (clears basket)
        service.checkout("checkout");

        // Create new service and verify basket is empty
        BasketService newService = new BasketService(dao, needService);
        Basket loaded = newService.get("checkout");
        assertTrue(loaded.getItems().isEmpty());
    }
}
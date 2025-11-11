package cupboard.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import cupboard.model.Need;
import cupboard.persistence.NeedFileDAO;
import cupboard.service.NeedService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@Tag("Integration")
class NeedControllerIntegrationTest {

    private final String TEST_PATH = "target/test-data/needs-controller-integration.json";

    @BeforeEach
    void setUp() {
        try {
            Path p = Path.of(TEST_PATH);
            if (Files.exists(p)) {
                Files.delete(p);
            }
            // Ensure parent directories exist
            Files.createDirectories(p.getParent());
        } catch (Exception ignored) {}
    }

    @Test
    void create_updatesPersistence() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        NeedFileDAO dao = new NeedFileDAO(mapper, TEST_PATH);
        NeedService service = new NeedService(dao);
        NeedController controller = new NeedController(service);

        Need n = new Need("blanket", 12.5, 2, "Clothing");
        var resp = controller.create("admin", n);
        assertEquals(200, resp.getStatusCode().value());

        // recreate service to simulate restart/read-from-disk
        NeedService newService = new NeedService(new NeedFileDAO(mapper, TEST_PATH));
        Need fetched = newService.getNeed("blanket");
        assertNotNull(fetched);
        assertEquals("blanket", fetched.getName());
    }

    @Test
    void update_updatesPersistence() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        NeedFileDAO dao = new NeedFileDAO(mapper, TEST_PATH);
        NeedService service = new NeedService(dao);
        NeedController controller = new NeedController(service);

        // create first
        Need n = new Need("socks", 3.0, 10, "Clothing");
        controller.create("admin", n);

        // update
        Need updated = new Need("socks", 4.5, 8, "Clothing");
        var resp = controller.update("admin", "socks", updated);
        assertEquals(200, resp.getStatusCode().value());

        NeedService newService = new NeedService(new NeedFileDAO(mapper, TEST_PATH));
        Need fetched = newService.getNeed("socks");
        assertNotNull(fetched);
        assertEquals(4.5, fetched.getCost());
        assertEquals(8, fetched.getQuantity());
    }

    @Test
    void delete_removesFromPersistence() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        NeedFileDAO dao = new NeedFileDAO(mapper, TEST_PATH);
        NeedService service = new NeedService(dao);
        NeedController controller = new NeedController(service);

        // create then delete
        Need n = new Need("to-remove", 1.0, 1, "Misc");
        controller.create("admin", n);

        var resp = controller.delete("admin", "to-remove");
        assertEquals(200, resp.getStatusCode().value());

        NeedService newService = new NeedService(new NeedFileDAO(mapper, TEST_PATH));
        assertNull(newService.getNeed("to-remove"));
    }
}

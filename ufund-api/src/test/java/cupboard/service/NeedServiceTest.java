package cupboard.service;

import cupboard.model.Need;
import cupboard.persistence.NeedFileDAO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Tag("Persistence-tier")
class NeedServiceTest {

    private NeedService service;
    private String testFilePath;

    @BeforeEach
    void setUp() {
        // Use a unique test file per test to avoid data accumulation
        testFilePath = "target/test-data/needs-service-" + System.nanoTime() + ".json";
        
        // Clean up any existing test file
        try {
            Path p = Path.of(testFilePath);
            if (Files.exists(p)) Files.delete(p);
        } catch (Exception ignored) {}
        
        // Use a file-backed DAO pointed at a test-specific file so persistence
        // wiring compiles and the service can operate normally in unit tests.
        ObjectMapper mapper = new ObjectMapper();
        NeedFileDAO dao = new NeedFileDAO(mapper, testFilePath);
        service = new NeedService(dao);
    }

    @Test
    void createAndGet_happyPath() {
        // Setup
        Need need = new Need("blanket", 12.5, 2, "Clothing");

        // Invoke
        service.createNeed(need);

        // Analyze
        Need fetched = service.getNeed("blanket");
        assertNotNull(fetched);
        assertEquals("blanket", fetched.getName());
    }

    @Test
    void search_caseInsensitiveMatches() {
        // Setup
        service.createNeed(new Need("Blanket", 12.5, 2, "Clothing"));
        service.createNeed(new Need("socks", 3.0, 10, "Clothing"));

        // Invoke
        List<Need> results = service.searchNeeds("blank");

        // Analyze
        assertEquals(1, results.size());
        assertEquals("Blanket", results.get(0).getName());
    }

    @Test
    void updateAndDelete() {
        // Setup
        Need n = new Need("blanket", 12.5, 2, "Clothing");
        service.createNeed(n);

        // Invoke update
        Need updated = new Need("blanket", 9.99, 5, "Clothing");
        service.updateNeed("blanket", updated);

        // Analyze update
        Need fetched = service.getNeed("blanket");
        assertEquals(9.99, fetched.getCost());
        assertEquals(5, fetched.getQuantity());

        // Invoke delete
        boolean deleted = service.deleteNeed("blanket");

        // Analyze delete
        assertTrue(deleted);
        assertNull(service.getNeed("blanket"));
    }

}

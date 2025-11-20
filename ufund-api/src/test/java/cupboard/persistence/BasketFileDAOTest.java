package cupboard.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.charset.StandardCharsets;
import cupboard.model.Basket;
import cupboard.model.BasketItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@Tag("Persistence-tier")
class BasketFileDAOTest {

    private ObjectMapper mapper;
    private BasketFileDAO dao;
    private final String testPath = "target/test-data/baskets-test.json";

    @BeforeEach
    void setUp() {
        mapper = new ObjectMapper();
        // Ensure test data exists even after a clean: create target/test-data and write expected JSON
        try {
            Path p = Path.of(testPath);
            if (!Files.exists(p.getParent())) Files.createDirectories(p.getParent());
            String contents = "[\n  {\n    \"username\": \"helper1\",\n    \"items\": [\n      { \"name\": \"water\", \"quantity\": 2 },\n      { \"name\": \"socks\", \"quantity\": 1 }\n    ]\n  },\n  {\n    \"username\": \"helper2\",\n    \"items\": [\n      { \"name\": \"socks\", \"quantity\": 1 }\n    ]\n  }\n]\n";
            Files.write(p, contents.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (Exception e) {
            // IOException or other file I/O errors can be safely ignored as tests will fail visibly
        }

        dao = new BasketFileDAO(mapper, testPath);
    }

    @Test
    void loadAll_fileExists_returnsBaskets() {
        try {
            Map<String, Basket> baskets = dao.loadAll();
            assertNotNull(baskets);
            assertEquals(2, baskets.size());

            // Check helper1's basket
            Basket b1 = baskets.get("helper1");
            assertNotNull(b1);
            assertEquals(2, b1.getItems().size());
            assertEquals("water", b1.getItems().get(0).getName());
            assertEquals(2, b1.getItems().get(0).getQuantity());

            // Check helper2's basket
            Basket b2 = baskets.get("helper2");
            assertNotNull(b2);
            assertEquals(1, b2.getItems().size());
            assertEquals("socks", b2.getItems().get(0).getName());
        } catch (IOException e) {
            fail("Failed to load baskets: " + e.getMessage());
        }
    }

    @Test
    void loadAll_fileMissing_returnsEmptyMap() {
        try {
            // Use a non-existent path
            dao = new BasketFileDAO(mapper, "target/test-data/missing.json");
            Map<String, Basket> baskets = dao.loadAll();
            assertNotNull(baskets);
            assertTrue(baskets.isEmpty());
        } catch (IOException e) {
            fail("Failed to load empty baskets map: " + e.getMessage());
        }
    }

    @Test
    void saveAll_writesAndCanReload() {
        try {
            // Create test data
            Basket basket = new Basket("tester");
            basket.getItems().add(new BasketItem("water", 1));
            Map<String, Basket> toSave = Map.of("tester", basket);

            // Save to a new test file
            String saveTestPath = "target/test-data/baskets-save-test.json";
            dao = new BasketFileDAO(mapper, saveTestPath);
            dao.saveAll(toSave);

            // Verify file exists and can be reloaded
            assertTrue(new File(saveTestPath).exists());
            Map<String, Basket> reloaded = dao.loadAll();
            assertEquals(1, reloaded.size());
            assertNotNull(reloaded.get("tester"));
            assertEquals(1, reloaded.get("tester").getItems().size());
            assertEquals("water", reloaded.get("tester").getItems().get(0).getName());
        } catch (IOException e) {
            fail("Failed to save and reload baskets: " + e.getMessage());
        }
    }

    @Test
    void saveAll_createsParentDirectories() {
        try {
            // Use a path with non-existent parent directories
            String deepPath = "target/test-data/deep/nested/dir/baskets.json";
            dao = new BasketFileDAO(mapper, deepPath);

            Basket basket = new Basket("deep");
            dao.saveAll(Map.of("deep", basket));

            // Verify directories were created and file exists
            File f = new File(deepPath);
            assertTrue(f.exists());
            assertTrue(f.getParentFile().exists());
        } catch (IOException e) {
            fail("Failed to save baskets with parent directories: " + e.getMessage());
        }
    }
}
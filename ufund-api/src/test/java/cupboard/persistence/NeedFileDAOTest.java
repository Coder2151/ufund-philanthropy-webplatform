package cupboard.persistence;

import cupboard.model.Need;
import cupboard.model.Priority;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for NeedFileDAO.
 */
class NeedFileDAOTest {

    private NeedFileDAO dao;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        String filePath = tempDir.resolve("needs.json").toString();
        dao = new NeedFileDAO(filePath);
    }

    @Test
    void testFindAllEmpty() throws IOException {
        List<Need> needs = dao.findAll();
        assertNotNull(needs);
        assertTrue(needs.isEmpty());
    }

    @Test
    void testSaveAndFindAll() throws IOException {
        Need n1 = new Need("Water", 10.0, 5, "Food");
        Need n2 = new Need("Blanket", 20.0, 2, "Clothing");

        dao.saveAll(List.of(n1, n2));
        List<Need> result = dao.findAll();

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(n -> n.getName().equals("Water")));
        assertTrue(result.stream().anyMatch(n -> n.getName().equals("Blanket")));
    }

    @Test
    void testFilterAndSort_Search() throws IOException {
        Need n1 = new Need("Water Bottle", 10.0, 5, "Food");
        Need n2 = new Need("Wool Blanket", 20.0, 2, "Clothing");
        dao.saveAll(List.of(n1, n2));

        List<Need> result = dao.filterAndSort("water", null, null);
        assertEquals(1, result.size());
        assertEquals("Water Bottle", result.get(0).getName());
    }

    @Test
    void testFilterAndSort_Category() throws IOException {
        Need n1 = new Need("Water", 10.0, 5, "Food");
        n1.setCategories(List.of("Food"));
        Need n2 = new Need("Blanket", 20.0, 2, "Clothing");
        n2.setCategories(List.of("Clothing"));
        dao.saveAll(List.of(n1, n2));

        List<Need> result = dao.filterAndSort(null, List.of("Clothing"), null);
        assertEquals(1, result.size());
        assertEquals("Blanket", result.get(0).getName());
    }

    @Test
    void testFilterAndSort_PriorityDesc() throws IOException {
        Need n1 = new Need("Low Priority", 10.0, 5, "Food");
        n1.setPriority(Priority.MEDIUM);
        Need n2 = new Need("High Priority", 20.0, 2, "Clothing");
        n2.setPriority(Priority.HIGH);
        Need n3 = new Need("Critical Priority", 30.0, 1, "Medical");
        n3.setPriority(Priority.CRITICAL);

        dao.saveAll(List.of(n1, n2, n3));

        List<Need> result = dao.filterAndSort(null, null, "priorityDesc");
        assertEquals(3, result.size());
        assertEquals(Priority.CRITICAL, result.get(0).getPriority());
        assertEquals(Priority.HIGH, result.get(1).getPriority());
        assertEquals(Priority.MEDIUM, result.get(2).getPriority());
    }

    @Test
    void testFilterAndSort_NeededByAsc() throws IOException {
        Need n1 = new Need("Later", 10.0, 5, "Food");
        n1.setNeededBy("2025-12-31");
        Need n2 = new Need("Sooner", 20.0, 2, "Clothing");
        n2.setNeededBy("2025-01-01");
        Need n3 = new Need("No Date", 30.0, 1, "Medical");
        n3.setNeededBy(null);

        dao.saveAll(List.of(n1, n2, n3));

        List<Need> result = dao.filterAndSort(null, null, "neededByAsc");
        assertEquals(3, result.size());
        // Expecting Sooner (Jan), Later (Dec), No Date (nulls last or first depending on impl, usually last in standard comparators but let's check impl)
        // Checking implementation: Comparator.comparing(Need::getNeededBy, Comparator.nullsLast(Comparator.naturalOrder()))
        
        assertEquals("Sooner", result.get(0).getName());
        assertEquals("Later", result.get(1).getName());
        assertEquals("No Date", result.get(2).getName());
    }
}

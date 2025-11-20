package cupboard.persistence;

import cupboard.model.Bundle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for BundleFileDAO.
 */
class BundleFileDAOTest {

    private BundleFileDAO dao;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        String filePath = tempDir.resolve("bundles.json").toString();
        dao = new BundleFileDAO(filePath);
    }

    @Test
    void testFindAllEmpty() throws IOException {
        List<Bundle> bundles = dao.findAll();
        assertNotNull(bundles);
        assertTrue(bundles.isEmpty());
    }

    @Test
    void testSaveAndFindAll() throws IOException {
        // Setup
        Bundle b1 = new Bundle();
        b1.setId("1");
        b1.setName("Bundle 1");
        
        Bundle b2 = new Bundle();
        b2.setId("2");
        b2.setName("Bundle 2");

        // Execute
        dao.saveAll(List.of(b1, b2));
        List<Bundle> result = dao.findAll();

        // Assert
        assertEquals(2, result.size());
        assertEquals("1", result.get(0).getId());
        assertEquals("2", result.get(1).getId());
    }

    @Test
    void testFindById() throws IOException {
        // Setup
        Bundle b1 = new Bundle();
        b1.setId("1");
        b1.setName("Bundle 1");
        dao.saveAll(List.of(b1));

        // Execute
        Optional<Bundle> result = dao.findById("1");
        Optional<Bundle> notFound = dao.findById("99");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Bundle 1", result.get().getName());
        assertFalse(notFound.isPresent());
    }

    @Test
    void testUpsertNew() throws IOException {
        // Setup
        Bundle b1 = new Bundle();
        b1.setId("1");
        b1.setName("Bundle 1");

        // Execute
        dao.upsert(b1);
        List<Bundle> result = dao.findAll();

        // Assert
        assertEquals(1, result.size());
        assertEquals("Bundle 1", result.get(0).getName());
    }

    @Test
    void testUpsertUpdate() throws IOException {
        // Setup
        Bundle b1 = new Bundle();
        b1.setId("1");
        b1.setName("Bundle 1");
        dao.saveAll(List.of(b1));

        Bundle updated = new Bundle();
        updated.setId("1");
        updated.setName("Updated Bundle");

        // Execute
        dao.upsert(updated);
        List<Bundle> result = dao.findAll();

        // Assert
        assertEquals(1, result.size());
        assertEquals("Updated Bundle", result.get(0).getName());
    }

    @Test
    void testDelete() throws IOException {
        // Setup
        Bundle b1 = new Bundle();
        b1.setId("1");
        dao.saveAll(List.of(b1));

        // Execute
        boolean deleted = dao.delete("1");
        boolean notDeleted = dao.delete("99");
        List<Bundle> result = dao.findAll();

        // Assert
        assertTrue(deleted);
        assertFalse(notDeleted);
        assertTrue(result.isEmpty());
    }
}

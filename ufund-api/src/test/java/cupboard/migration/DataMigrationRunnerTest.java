package cupboard.migration;

import cupboard.model.Need;
import cupboard.model.Priority;
import cupboard.persistence.NeedFileDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DataMigrationRunnerTest {

    private NeedFileDAO needDao;
    private DataMigrationRunner runner;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        needDao = mock(NeedFileDAO.class);
        runner = new DataMigrationRunner(needDao);
        
        // Set file paths to temp dir
        ReflectionTestUtils.setField(runner, "needsPath", tempDir.resolve("needs.json").toString());
        ReflectionTestUtils.setField(runner, "bundlesPath", tempDir.resolve("bundles.json").toString());
    }

    @Test
    void run_migratesNeeds() throws Exception {
        // Setup
        Need n1 = new Need("n1", 10, 1, "type"); // Missing priority/categories
        // Force fields to null to simulate old data
        ReflectionTestUtils.setField(n1, "priority", null);
        ReflectionTestUtils.setField(n1, "categories", null);
        
        when(needDao.findAll()).thenReturn(new ArrayList<>(List.of(n1)));

        // Execute
        runner.run();

        // Assert
        verify(needDao).saveAll(anyList());
        assertNotNull(n1.getPriority());
        assertEquals(Priority.MEDIUM, n1.getPriority());
        assertNotNull(n1.getCategories());
    }

    @Test
    void run_noMigrationNeeded() throws Exception {
        // Setup
        Need n1 = new Need("n1", 10, 1, "type");
        n1.setPriority(Priority.HIGH);
        n1.setCategories(List.of("Cat"));
        
        when(needDao.findAll()).thenReturn(new ArrayList<>(List.of(n1)));

        // Execute
        runner.run();

        // Assert
        verify(needDao, never()).saveAll(anyList());
    }

    @Test
    void run_createsBundlesFile() throws Exception {
        // Setup
        when(needDao.findAll()).thenReturn(new ArrayList<>());
        Path bundlesPath = tempDir.resolve("bundles.json");
        
        // Execute
        runner.run();

        // Assert
        assertTrue(Files.exists(bundlesPath));
        assertEquals("[]", Files.readString(bundlesPath));
    }

    @Test
    void run_bundlesFileExists() throws Exception {
        // Setup
        when(needDao.findAll()).thenReturn(new ArrayList<>());
        Path bundlesPath = tempDir.resolve("bundles.json");
        Files.writeString(bundlesPath, "[{}]");
        
        // Execute
        runner.run();

        // Assert
        assertEquals("[{}]", Files.readString(bundlesPath)); // Should not be overwritten
    }

    @Test
    void run_handlesDaoException() throws Exception {
        // Setup
        when(needDao.findAll()).thenThrow(new IOException("Read error"));

        // Execute
        assertDoesNotThrow(() -> runner.run());
        
        // Assert
        // Should proceed to check bundles file even if needs read fails
        Path bundlesPath = tempDir.resolve("bundles.json");
        assertTrue(Files.exists(bundlesPath));
    }
}

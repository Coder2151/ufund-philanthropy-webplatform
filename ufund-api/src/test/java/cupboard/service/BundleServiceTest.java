package cupboard.service;

import cupboard.model.Bundle;
import cupboard.persistence.BundleFileDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BundleService.
 */
class BundleServiceTest {

    private BundleFileDAO dao;
    private BundleService service;

    @BeforeEach
    void setUp() {
        dao = mock(BundleFileDAO.class);
        service = new BundleService(dao);
    }

    @Test
    void testList() throws IOException {
        // Setup
        when(dao.findAll()).thenReturn(List.of(new Bundle()));

        // Execute
        List<Bundle> result = service.list();

        // Assert
        assertEquals(1, result.size());
        verify(dao).findAll();
    }

    @Test
    void testGet() throws IOException {
        // Setup
        Bundle bundle = new Bundle();
        bundle.setId("1");
        when(dao.findById("1")).thenReturn(Optional.of(bundle));

        // Execute
        Optional<Bundle> result = service.get("1");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("1", result.get().getId());
        verify(dao).findById("1");
    }

    @Test
    void testUpsertValid() throws IOException {
        // Setup
        Bundle bundle = new Bundle();
        bundle.setId("1");
        bundle.setName("Test");
        bundle.setPrice(10);
        bundle.setContents(Map.of("Item", 1));

        // Execute
        Bundle result = service.upsert(bundle);

        // Assert
        assertNotNull(result);
        verify(dao).upsert(bundle);
    }

    @Test
    void testUpsertInvalidId() {
        // Setup
        Bundle bundle = new Bundle();
        bundle.setName("Test");

        // Execute & Assert
        assertThrows(IllegalArgumentException.class, () -> service.upsert(bundle));
    }

    @Test
    void testUpsertInvalidName() {
        // Setup
        Bundle bundle = new Bundle();
        bundle.setId("1");

        // Execute & Assert
        assertThrows(IllegalArgumentException.class, () -> service.upsert(bundle));
    }

    @Test
    void testUpsertInvalidPrice() {
        // Setup
        Bundle bundle = new Bundle();
        bundle.setId("1");
        bundle.setName("Test");
        bundle.setPrice(-1);

        // Execute & Assert
        assertThrows(IllegalArgumentException.class, () -> service.upsert(bundle));
    }

    @Test
    void testUpsertInvalidContents() {
        // Setup
        Bundle bundle = new Bundle();
        bundle.setId("1");
        bundle.setName("Test");
        bundle.setPrice(10);
        bundle.setContents(Map.of("", 1)); // Empty key

        // Execute & Assert
        assertThrows(IllegalArgumentException.class, () -> service.upsert(bundle));
    }

    @Test
    void testDelete() throws IOException {
        // Setup
        when(dao.delete("1")).thenReturn(true);

        // Execute
        boolean result = service.delete("1");

        // Assert
        assertTrue(result);
        verify(dao).delete("1");
    }
}

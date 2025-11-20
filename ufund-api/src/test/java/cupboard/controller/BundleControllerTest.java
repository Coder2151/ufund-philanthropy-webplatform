package cupboard.controller;

import cupboard.model.Bundle;
import cupboard.service.BundleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BundleController.
 */
class BundleControllerTest {

    private BundleService service;
    private BundleController controller;

    @BeforeEach
    void setUp() {
        service = mock(BundleService.class);
        controller = new BundleController(service);
    }

    @Test
    void testList() throws IOException {
        // Setup
        when(service.list()).thenReturn(List.of(new Bundle()));

        // Execute
        List<Bundle> result = controller.list();

        // Assert
        assertEquals(1, result.size());
        verify(service).list();
    }

    @Test
    void testGetFound() throws IOException {
        // Setup
        Bundle bundle = new Bundle();
        bundle.setId("1");
        when(service.get("1")).thenReturn(Optional.of(bundle));

        // Execute
        Bundle result = controller.get("1");

        // Assert
        assertEquals("1", result.getId());
    }

    @Test
    void testGetNotFound() throws IOException {
        // Setup
        when(service.get("1")).thenReturn(Optional.empty());

        // Execute & Assert
        assertThrows(IllegalArgumentException.class, () -> controller.get("1"));
    }

    @Test
    void testCreateSuccess() throws IOException {
        // Setup
        Bundle bundle = new Bundle();
        bundle.setId("1");
        when(service.upsert(bundle)).thenReturn(bundle);

        // Execute
        Bundle result = controller.create("admin", bundle);

        // Assert
        assertEquals("1", result.getId());
        verify(service).upsert(bundle);
    }

    @Test
    void testCreateUnauthorized() {
        // Setup
        Bundle bundle = new Bundle();

        // Execute & Assert
        assertThrows(IllegalArgumentException.class, () -> controller.create("user", bundle));
    }

    @Test
    void testUpdateSuccess() throws IOException {
        // Setup
        Bundle bundle = new Bundle();
        bundle.setId("1");
        when(service.upsert(bundle)).thenReturn(bundle);

        // Execute
        Bundle result = controller.update("admin", "1", bundle);

        // Assert
        assertEquals("1", result.getId());
        verify(service).upsert(bundle);
    }

    @Test
    void testUpdateUnauthorized() {
        // Setup
        Bundle bundle = new Bundle();

        // Execute & Assert
        assertThrows(IllegalArgumentException.class, () -> controller.update("user", "1", bundle));
    }

    @Test
    void testDeleteSuccess() throws IOException {
        // Setup
        when(service.delete("1")).thenReturn(true);

        // Execute
        controller.delete("admin", "1");

        // Assert
        verify(service).delete("1");
    }

    @Test
    void testDeleteNotFound() throws IOException {
        // Setup
        when(service.delete("1")).thenReturn(false);

        // Execute & Assert
        assertThrows(IllegalArgumentException.class, () -> controller.delete("admin", "1"));
    }

    @Test
    void testDeleteUnauthorized() {
        // Execute & Assert
        assertThrows(IllegalArgumentException.class, () -> controller.delete("user", "1"));
    }
}

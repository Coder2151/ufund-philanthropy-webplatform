package cupboard.controller;

import cupboard.model.Need;
import cupboard.service.NeedService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("Controller-tier")
class NeedControllerTest {

    private NeedService service;
    private NeedController controller;

    @BeforeEach
    void setUp() {
        service = Mockito.mock(NeedService.class);
        controller = new NeedController(service);
    }

    @Test
    void create_happyPath_returnsCreatedNeed() {
        // Setup
        Need need = new Need("blanket", 12.5, 2, "Clothing");
        when(service.createNeed(ArgumentMatchers.any(Need.class))).thenReturn(need);

        // Invoke
        var response = controller.create("admin", need);

        // Analyze
        assertNotNull(response);
    assertEquals(200, response.getStatusCode().value());
        assertEquals(need, response.getBody());
        verify(service, times(1)).createNeed(need);
    }

    @Test
    void get_existingName_returnsNeed() {
        // Setup
        Need need = new Need("blanket", 12.5, 2, "Clothing");
        when(service.getNeed("blanket")).thenReturn(need);

        // Invoke
        var response = controller.get("blanket");

        // Analyze
    assertEquals(200, response.getStatusCode().value());
        assertEquals(need, response.getBody());
        verify(service).getNeed("blanket");
    }

    @Test
    void get_missingName_returnsNotFound() {
        // Setup
        when(service.getNeed("nope")).thenReturn(null);

        // Invoke
        var response = controller.get("nope");

        // Analyze
    assertEquals(404, response.getStatusCode().value());
        assertNull(response.getBody());
        verify(service).getNeed("nope");
    }

    @Test
    void listAll_returnsAll() {
        // Setup
        Need n1 = new Need("blanket", 12.5, 2, "Clothing");
        Need n2 = new Need("socks", 3.0, 10, "Clothing");
        when(service.listAll()).thenReturn(List.of(n1, n2));

        // Invoke
        var response = controller.listAll();

        // Analyze
    assertEquals(200, response.getStatusCode().value());
        assertEquals(2, response.getBody().size());
        verify(service).listAll();
    }

    @Test
    void search_returnsFilteredResults() {
        // Setup
    Need n1 = new Need("blanket", 12.5, 2, "Clothing");
    when(service.searchNeeds("blank")).thenReturn(List.of(n1));

        // Invoke
        var response = controller.search("blank");

        // Analyze
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
        assertEquals("blanket", response.getBody().get(0).getName());
        verify(service).searchNeeds("blank");
    }

    @Test
    void update_happyPath_returnsUpdated() {
        // Setup
        Need updated = new Need("blanket", 10.0, 5, "Clothing");
        when(service.updateNeed(eq("blanket"), any(Need.class))).thenReturn(updated);

        // Invoke
        var response = controller.update("admin", "blanket", updated);

        // Analyze
    assertEquals(200, response.getStatusCode().value());
        assertEquals(updated, response.getBody());
        verify(service).updateNeed("blanket", updated);
    }

    @Test
    void delete_existing_returnsOk() {
        // Setup
        when(service.deleteNeed("blanket")).thenReturn(true);

        // Invoke
        var response = controller.delete("admin", "blanket");

        // Analyze
    assertEquals(200, response.getStatusCode().value());
        verify(service).deleteNeed("blanket");
    }

    @Test
    void delete_missing_returnsNotFound() {
        // Setup
        when(service.deleteNeed("nope")).thenReturn(false);

        // Invoke
        var response = controller.delete("admin", "nope");

        // Analyze
    assertEquals(404, response.getStatusCode().value());
        verify(service).deleteNeed("nope");
    }

    @Test
    void create_nonAdmin_returnsForbidden() {
        Need need = new Need("blanket", 12.5, 2, "Clothing");
        when(service.createNeed(ArgumentMatchers.any(Need.class))).thenReturn(need);

        var response = controller.create("bob", need);
        assertEquals(403, response.getStatusCode().value());
        verify(service, times(0)).createNeed(any());
    }

    @Test
    void update_nonAdmin_returnsForbidden() {
        Need updated = new Need("blanket", 10.0, 5, "Clothing");
        when(service.updateNeed(eq("blanket"), any(Need.class))).thenReturn(updated);

        var response = controller.update("alice", "blanket", updated);
        assertEquals(403, response.getStatusCode().value());
        verify(service, times(0)).updateNeed(anyString(), any());
    }

    @Test
    void delete_nonAdmin_returnsForbidden() {
        when(service.deleteNeed("blanket")).thenReturn(true);

        var response = controller.delete("charlie", "blanket");
        assertEquals(403, response.getStatusCode().value());
        verify(service, times(0)).deleteNeed(anyString());
    }

}

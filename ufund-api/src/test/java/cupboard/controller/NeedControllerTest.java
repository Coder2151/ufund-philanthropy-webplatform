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
        when(service.list("blank", null, null)).thenReturn(List.of(n1));

        // Invoke
        var response = controller.list("blank", null, null);

        // Analyze
        assertEquals(1, response.size());
        assertEquals("blanket", response.get(0).getName());
        verify(service).list("blank", null, null);
    }

    @Test
    void list_withCategoriesAndSort() {
        // Setup
        Need n1 = new Need("blanket", 12.5, 2, "Clothing");
        when(service.list(null, List.of("Clothing"), "neededByAsc")).thenReturn(List.of(n1));

        // Invoke
        var response = controller.list(null, "Clothing", "neededByAsc");

        // Analyze
        assertEquals(1, response.size());
        verify(service).list(null, List.of("Clothing"), "neededByAsc");
    }

    @Test
    void update_happyPath_returnsUpdated() {
        // Setup
        Need updated = new Need("blanket", 10.0, 5, "Clothing");
        when(service.update("blanket", updated)).thenReturn(updated);

        // Invoke
        var response = controller.update("blanket", updated);

        // Analyze
        assertEquals(updated, response);
        verify(service).update("blanket", updated);
    }

    @Test
    void delete_existing_returnsOk() {
        // Setup
        when(service.deleteNeed("blanket")).thenReturn(true);

        // Invoke
        var response = controller.delete("blanket");

        // Analyze
        assertEquals(200, response.getStatusCode().value());
        verify(service).deleteNeed("blanket");
    }

    @Test
    void delete_missing_returnsNotFound() {
        // Setup
        when(service.deleteNeed("nope")).thenReturn(false);

        // Invoke
        var response = controller.delete("nope");

        // Analyze
        assertEquals(404, response.getStatusCode().value());
        verify(service).deleteNeed("nope");
    }

    @Test
    void delete_exception_returns500() {
        // Setup
        when(service.deleteNeed("error")).thenThrow(new RuntimeException("DB Error"));

        // Invoke
        var response = controller.delete("error");

        // Analyze
        assertEquals(500, response.getStatusCode().value());
    }

    @Test
    void getById_returnsOkWhenFound() {
        // Setup
        Need n = new Need("blanket", 12.5, 2, "Clothing");
        when(service.getNeed("1")).thenReturn(n);

        // Invoke
        var response = controller.getById("1");

        // Analyze
        assertEquals(200, response.getStatusCode().value());
        assertEquals(n, response.getBody());
    }

    @Test
    void getById_returnsNotFoundWhenMissing() {
        // Setup
        when(service.getNeed("1")).thenReturn(null);

        // Invoke
        var response = controller.getById("1");

        // Analyze
        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void getById_exception_returns500() {
        // Setup
        when(service.getNeed("error")).thenThrow(new RuntimeException("DB Error"));

        // Invoke
        var response = controller.getById("error");

        // Analyze
        assertEquals(500, response.getStatusCode().value());
    }

    @Test
    void legacyCreate_admin_returnsOk() {
        // Setup
        Need n = new Need("blanket", 12.5, 2, "Clothing");
        when(service.createNeed(any())).thenReturn(n);

        // Invoke
        var response = controller.create("admin", n);

        // Analyze
        assertEquals(200, response.getStatusCode().value());
        assertEquals(n, response.getBody());
    }

    @Test
    void legacyCreate_nonAdmin_returnsForbidden() {
        // Invoke
        var response = controller.create("user", new Need());

        // Analyze
        assertEquals(403, response.getStatusCode().value());
    }

    @Test
    void list_parsesCategories() {
        when(service.list(any(), any(), any())).thenReturn(List.of());
        
        controller.list(null, " a , b ,  ", null);
        
        verify(service).list(null, List.of("a", "b"), null);
    }

    @Test
    void list_emptyCategories_returnsAll() {
        when(service.list(any(), isNull(), any())).thenReturn(List.of());
        controller.list(null, "", null);
        verify(service).list(null, null, null);
    }
}

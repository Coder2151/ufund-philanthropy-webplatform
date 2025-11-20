package cupboard.controller;

import cupboard.model.Basket;
import cupboard.model.BasketItem;
import cupboard.service.BasketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("Controller-tier")
class BasketControllerTest {

    private BasketService service;
    private BasketController controller;

    @BeforeEach
    void setUp() {
        service = Mockito.mock(BasketService.class);
        controller = new BasketController(service);
    }

    @Test
    void adminCannotAccess_getAddRemoveCheckout_return403() {
        var respGet = controller.get("admin");
        assertEquals(403, respGet.getStatusCode().value());

        var respAdd = controller.add("admin", "water", 1);
        assertEquals(403, respAdd.getStatusCode().value());

        var respRemove = controller.remove("admin", "water", 1);
        assertEquals(403, respRemove.getStatusCode().value());

        var respCheckout = controller.checkout("admin");
        assertEquals(403, respCheckout.getStatusCode().value());

        verifyNoInteractions(service);
    }

    @Test
    void helperGet_returnsBasketFromService() {
        Basket b = new Basket("helper1");
        b.getItems().add(new BasketItem("water", 2));
        when(service.get("helper1")).thenReturn(b);

        var resp = controller.get("helper1");
        assertEquals(200, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
        assertEquals("helper1", resp.getBody().getUsername());
        assertEquals(1, resp.getBody().getItems().size());
    }

    @Test
    void view_returnsEnrichedBasket() {
        // Setup
        Basket b = new Basket("helper1");
        when(service.getEnriched("helper1")).thenReturn(b);

        // Invoke
        Basket result = controller.view("helper1");

        // Assert
        assertEquals("helper1", result.getUsername());
        verify(service).getEnriched("helper1");
    }

    @Test
    void addItem_returnsCreated() {
        // Setup
        BasketItem item = new BasketItem("need", "water");
        item.setQuantity(1);
        Basket b = new Basket("helper1");
        when(service.getEnriched("helper1")).thenReturn(b);

        // Invoke
        ResponseEntity<?> response = controller.addItem(item, "helper1");

        // Assert
        assertEquals(201, response.getStatusCode().value());
        verify(service).addItem("helper1", item);
    }

    @Test
    void addItem_invalid_returnsBadRequest() {
        // Setup
        BasketItem item = new BasketItem("need", "water");
        doThrow(new IllegalArgumentException("Invalid")).when(service).addItem("helper1", item);

        // Invoke
        ResponseEntity<?> response = controller.addItem(item, "helper1");

        // Assert
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void removeItem_returnsOk() {
        // Setup
        Basket b = new Basket("helper1");
        when(service.getEnriched("helper1")).thenReturn(b);

        // Invoke
        ResponseEntity<?> response = controller.removeItem(0, "helper1");

        // Assert
        assertEquals(200, response.getStatusCode().value());
        verify(service).removeItem("helper1", 0);
    }

    @Test
    void removeItem_invalidIndex_returnsBadRequest() {
        // Setup
        doThrow(new IndexOutOfBoundsException("Invalid")).when(service).removeItem("helper1", 0);

        // Invoke
        ResponseEntity<?> response = controller.removeItem(0, "helper1");

        // Assert
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void checkout_returnsOk() {
        // Setup
        Map<String, Object> summary = Map.of("success", true);
        when(service.checkout("helper1")).thenReturn(summary);

        // Invoke
        ResponseEntity<?> response = controller.checkout("helper1");

        // Assert
        assertEquals(200, response.getStatusCode().value());
        assertEquals(summary, response.getBody());
    }

    @Test
    void checkout_admin_returnsForbidden() {
        // Invoke
        ResponseEntity<?> response = controller.checkout("admin");

        // Assert
        assertEquals(403, response.getStatusCode().value());
    }

    @Test
    void checkout_conflict_returnsConflict() {
        // Setup
        doThrow(new IllegalStateException("Error")).when(service).checkout("helper1");

        // Invoke
        ResponseEntity<?> response = controller.checkout("helper1");

        // Assert
        assertEquals(409, response.getStatusCode().value());
    }

    @Test
    void clear_returnsOk() {
        // Setup
        Basket b = new Basket("helper1");
        when(service.getEnriched("helper1")).thenReturn(b);

        // Invoke
        ResponseEntity<?> response = controller.clear("helper1");

        // Assert
        assertEquals(200, response.getStatusCode().value());
        verify(service).clearBasket("helper1");
    }

    @Test
    void view_defaultUser() {
        when(service.getEnriched("demo")).thenReturn(new Basket("demo"));
        controller.view(null);
        verify(service).getEnriched("demo");
    }

    @Test
    void view_whitespaceUser_usesDefault() {
        when(service.getEnriched("demo")).thenReturn(new Basket("demo"));
        controller.view("   ");
        verify(service).getEnriched("demo");
    }

    @Test
    void checkout_adminTrimmed_returnsForbidden() {
        var resp = controller.checkout(" admin ");
        assertEquals(403, resp.getStatusCode().value());
    }

    @Test
    void getCurrentUser_variations() {
        // Null -> "demo"
        when(service.getEnriched("demo")).thenReturn(new Basket("demo"));
        controller.view(null);
        verify(service).getEnriched("demo");
        
        // Empty -> "demo"
        clearInvocations(service);
        controller.view("");
        verify(service).getEnriched("demo");
        
        // Whitespace -> "demo"
        clearInvocations(service);
        controller.view("   ");
        verify(service).getEnriched("demo");
        
        // Valid -> "user"
        clearInvocations(service);
        when(service.getEnriched("user")).thenReturn(new Basket("user"));
        controller.view("user");
        verify(service).getEnriched("user");
    }
}

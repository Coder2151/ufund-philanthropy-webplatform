package cupboard.controller;

import cupboard.model.Basket;
import cupboard.model.BasketItem;
import cupboard.service.BasketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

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
    void helper_add_remove_checkout_forwardsToService() {
        // Setup add
        Basket addResult = new Basket("helper1");
        addResult.getItems().add(new BasketItem("water", 1));
        when(service.add("helper1", "water", 1)).thenReturn(addResult);

        var respAdd = controller.add("helper1", "water", 1);
        assertEquals(200, respAdd.getStatusCode().value());
        assertEquals(addResult, respAdd.getBody());
        verify(service).add("helper1", "water", 1);

        // Setup remove with qty
        Basket afterRemove = new Basket("helper1");
        when(service.remove("helper1", "water", 1)).thenReturn(afterRemove);

        var respRemove = controller.remove("helper1", "water", 1);
        assertEquals(200, respRemove.getStatusCode().value());
        verify(service).remove("helper1", "water", 1);

        // Setup remove entire line (qty null)
        Basket afterRemoveAll = new Basket("helper1");
        when(service.remove("helper1", "water", null)).thenReturn(afterRemoveAll);

        var respRemoveAll = controller.remove("helper1", "water", null);
        assertEquals(200, respRemoveAll.getStatusCode().value());
        verify(service).remove("helper1", "water", null);

        // Setup checkout
        Map<String, Object> checkoutSummary = Map.of(
            "success", true,
            "total", 100.0,
            "totalQuantity", 5,
            "items", new ArrayList<>()
        );
        when(service.checkout("helper1")).thenReturn(checkoutSummary);

        var respCheckout = controller.checkout("helper1");
        assertEquals(200, respCheckout.getStatusCode().value());
        verify(service).checkout("helper1");
    }
}

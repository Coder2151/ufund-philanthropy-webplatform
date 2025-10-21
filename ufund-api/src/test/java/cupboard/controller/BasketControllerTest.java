package cupboard.controller;

import cupboard.model.Basket;
import cupboard.model.BasketItem;
import cupboard.service.BasketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;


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
}

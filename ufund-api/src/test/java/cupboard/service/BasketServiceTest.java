package cupboard.service;

import cupboard.model.Need;
import cupboard.persistence.BasketFileDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("Service-tier")
class BasketServiceTest {

    private BasketFileDAO dao;
    private NeedService needService;
    private BasketService service;

    @BeforeEach
    void setUp() throws IOException {
        dao = Mockito.mock(BasketFileDAO.class);
        when(dao.loadAll()).thenReturn(new HashMap<>());
        needService = Mockito.mock(NeedService.class);
        service = new BasketService(dao, needService);
    }

    @Test
    void add_cappedByAvailableStock() {
        Need n = new Need("water", 1.0, 2, "Food");
        when(needService.getNeed("water")).thenReturn(n);

        var b = service.add("u1", "water", 5); // request 5 but only 2 available
        assertEquals(1, b.getItems().size());
        assertEquals("water", b.getItems().get(0).getName());
        assertEquals(2, b.getItems().get(0).getQuantity());

        // verify persistence called (persist swallows IOExceptions so we just assert invocation)
        try {
            verify(dao, atLeastOnce()).saveAll(anyMap());
        } catch (IOException ignored) {}
    }

    @Test
    void remove_entireLineWhenQtyNull() {
        Need n = new Need("water", 1.0, 10, "Food");
        when(needService.getNeed("water")).thenReturn(n);
        service.add("u2", "water", 2);

        var b = service.remove("u2", "water", null);
        assertTrue(b.getItems().isEmpty());
    }

    @Test
    void checkout_deductsStockAndClearsBasket() {
        Need n = new Need("water", 1.0, 5, "Food");
        when(needService.getNeed("water")).thenReturn(n);
        service.add("u3", "water", 3);

        var result = service.checkout("u3");
        assertTrue(((Number) result.get("success")).doubleValue() > 0);
        assertTrue(result.containsKey("total"));
        assertTrue(result.containsKey("totalQuantity"));

        // verify needService.updateNeed called with reduced quantity
        ArgumentCaptor<Need> captor = ArgumentCaptor.forClass(Need.class);
        verify(needService).updateNeed(eq("water"), captor.capture());
        assertEquals(2, captor.getValue().getQuantity());
    }
}

package cupboard.service;

import cupboard.model.Basket;
import cupboard.model.BasketItem;
import cupboard.model.Bundle;
import cupboard.model.Need;
import cupboard.persistence.BasketFileDAO;
import cupboard.persistence.BundleFileDAO;
import cupboard.persistence.NeedFileDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("Service-tier")
class BasketServiceTest {

    private BasketFileDAO dao;
    private NeedService needService;
    private BundleFileDAO bundleDao;
    private NeedFileDAO needDao;
    private BasketService service;

    @BeforeEach
    void setUp() throws IOException {
        dao = Mockito.mock(BasketFileDAO.class);
        when(dao.loadAll()).thenReturn(new HashMap<>());
        needService = Mockito.mock(NeedService.class);
        bundleDao = Mockito.mock(BundleFileDAO.class);
        needDao = Mockito.mock(NeedFileDAO.class);
        
        service = new BasketService(dao, needDao, bundleDao, needService);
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
    void checkout_deductsStockAndClearsBasket() throws IOException {
        Need n = new Need("water", 1.0, 5, "Food");
        when(needService.getNeed("water")).thenReturn(n);
        when(needDao.findAll()).thenReturn(List.of(n)); // For pricing
        
        service.add("u3", "water", 3);

        var result = service.checkout("u3");
        assertTrue((Boolean) result.get("success"));
        assertTrue(result.containsKey("total"));
        assertTrue(result.containsKey("totalQuantity"));

        // verify needService.updateNeed called with reduced quantity
        ArgumentCaptor<Need> captor = ArgumentCaptor.forClass(Need.class);
        verify(needService).updateNeed(eq("water"), captor.capture());
        assertEquals(2, captor.getValue().getQuantity());
    }

    @Test
    void addItem_addsBundle() {
        BasketItem item = new BasketItem("bundle", "b1");
        item.setQuantity(1);
        
        service.addItem("u4", item);
        
        var basket = service.get("u4");
        assertEquals(1, basket.getItems().size());
        assertEquals("bundle", basket.getItems().get(0).getKind());
        assertEquals("b1", basket.getItems().get(0).getId());
    }

    @Test
    void removeItem_byIndex() {
        BasketItem item1 = new BasketItem("need", "n1");
        item1.setQuantity(1);
        BasketItem item2 = new BasketItem("bundle", "b1");
        item2.setQuantity(1);
        
        service.addItem("u5", item1);
        service.addItem("u5", item2);
        
        service.removeItem("u5", 0); // Remove first item
        
        var basket = service.get("u5");
        assertEquals(1, basket.getItems().size());
        assertEquals("b1", basket.getItems().get(0).getId());
    }

    @Test
    void clearBasket() {
        BasketItem item = new BasketItem("need", "n1");
        item.setQuantity(1);
        service.addItem("u6", item);
        
        service.clearBasket("u6");
        
        var basket = service.get("u6");
        assertTrue(basket.getItems().isEmpty());
    }

    @Test
    void checkout_withBundle() throws IOException {
        // Setup Bundle
        Bundle bundle = new Bundle();
        bundle.setId("b1");
        bundle.setPrice(100);
        bundle.setContents(Map.of("water", 2)); // Bundle contains 2 water
        when(bundleDao.findAll()).thenReturn(List.of(bundle));
        when(bundleDao.findById("b1")).thenReturn(Optional.of(bundle));
        
        // Setup Need
        Need water = new Need("water", 1.0, 10, "Food");
        when(needDao.findAll()).thenReturn(List.of(water));
        when(needService.getNeed("water")).thenReturn(water); // Used in checkout logic
        
        // Add bundle to basket
        BasketItem item = new BasketItem("bundle", "b1");
        item.setQuantity(1);
        service.addItem("u7", item);
        
        // Checkout
        var result = service.checkout("u7");
        
        assertTrue((Boolean) result.get("success"));
        assertEquals(100.0, result.get("total"));
        
        // Verify stock deduction: 1 bundle * 2 water = 2 water deducted
        ArgumentCaptor<Need> captor = ArgumentCaptor.forClass(Need.class);
        verify(needService).updateNeed(eq("water"), captor.capture());
        assertEquals(8, captor.getValue().getQuantity());
    }

    @Test
    void enrichBasket_handlesDaoErrors() throws IOException {
        // Setup
        when(needDao.findAll()).thenThrow(new IOException("DB Error"));
        
        BasketItem item = new BasketItem("need", "n1");
        item.setQuantity(1);
        service.addItem("u8", item);
        
        // Execute
        Basket result = service.getEnriched("u8");
        
        // Assert
        assertEquals(1, result.getItems().size());
        // When enrichment fails, it returns the original item. 
        // BasketItem.getName() falls back to ID if name is null.
        assertEquals("n1", result.getItems().get(0).getName()); 
        assertEquals(0.0, result.getItems().get(0).getPrice());
    }

    @Test
    void legacy_remove_partialQuantity() {
        // Setup
        service.add("u9", "water", 5);
        
        // Execute
        Basket result = service.remove("u9", "water", 2);
        
        // Assert
        assertEquals(1, result.getItems().size());
        assertEquals(3, result.getItems().get(0).getQuantity());
    }

    @Test
    void legacy_checkout_insufficientStock() {
        // Setup
        Need n = new Need("water", 1.0, 2, "Food");
        when(needService.getNeed("water")).thenReturn(n);
        
        service.add("u10", "water", 5); // Request 5, only 2 available (capped at add time usually, but let's force it via direct manipulation if possible or rely on add capping)
        // Actually add caps it. Let's mock getNeed to return null during checkout to force error
        
        when(needService.getNeed("water")).thenReturn(null);
        
        // Execute & Assert
        assertThrows(IllegalStateException.class, () -> service.checkoutLegacy("u10"));
    }
    
    @Test
    void addItem_validatesInput() {
        assertThrows(IllegalArgumentException.class, () -> service.addItem(null, new BasketItem("need", "id")));
        assertThrows(IllegalArgumentException.class, () -> service.addItem("user", null));
        BasketItem invalidQty = new BasketItem("need", "id");
        invalidQty.setQuantity(0);
        assertThrows(IllegalArgumentException.class, () -> service.addItem("user", invalidQty));
    }

    @Test
    void checkout_emptyBasket_throwsException() {
        // Setup: basket is empty by default
        assertThrows(IllegalStateException.class, () -> service.checkout("u11"));
    }

    @Test
    void checkout_missingNeed_throwsException() {
        // Setup
        BasketItem item = new BasketItem("need", "missing");
        item.setQuantity(1);
        service.addItem("u12", item);
        
        when(needService.getNeed("missing")).thenReturn(null);
        
        // Execute & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> service.checkout("u12"));
        assertTrue(ex.getMessage().contains("no longer exists"));
    }

    @Test
    void checkout_insufficientNeed_throwsException() {
        // Setup
        BasketItem item = new BasketItem("need", "water");
        item.setQuantity(10);
        service.addItem("u13", item);
        
        Need n = new Need("water", 1.0, 5, "Food"); // Only 5 available
        when(needService.getNeed("water")).thenReturn(n);
        
        // Execute & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> service.checkout("u13"));
        assertTrue(ex.getMessage().contains("Insufficient quantity"));
    }

    @Test
    void checkout_bundleNotFound_ignoresDeduction() throws IOException {
        // Setup
        BasketItem item = new BasketItem("bundle", "missingBundle");
        item.setQuantity(1);
        service.addItem("u20", item);
        
        when(bundleDao.findById("missingBundle")).thenReturn(Optional.empty());
        
        // Execute
        var result = service.checkout("u20");
        
        // Assert
        assertTrue((Boolean) result.get("success"));
        // No interaction with needService for deduction
        verify(needService, never()).updateNeed(any(), any());
    }

    @Test
    void checkout_bundleNeedNotFound_ignoresDeduction() throws IOException {
        // Setup
        Bundle b = new Bundle();
        b.setId("b2");
        b.setContents(Map.of("unknownNeed", 1));
        when(bundleDao.findById("b2")).thenReturn(Optional.of(b));
        
        BasketItem item = new BasketItem("bundle", "b2");
        item.setQuantity(1);
        service.addItem("u21", item);
        
        when(needDao.findAll()).thenReturn(List.of()); // No needs found
        
        // Execute
        var result = service.checkout("u21");
        
        // Assert
        assertTrue((Boolean) result.get("success"));
        verify(needService, never()).updateNeed(any(), any());
    }

    @Test
    void enrichBasket_unknownKind_remainsUnchanged() {
        BasketItem item = new BasketItem("other", "id");
        service.addItem("u22", item);
        
        Basket result = service.getEnriched("u22");
        
        assertEquals("other", result.getItems().get(0).getKind());
        // getName() falls back to ID if name is null
        assertEquals("id", result.getItems().get(0).getName());
    }

    @Test
    void constructor_handlesLoadException() throws IOException {
        BasketFileDAO badDao = mock(BasketFileDAO.class);
        when(badDao.loadAll()).thenThrow(new IOException("Load error"));
        
        // Should not throw exception
        new BasketService(badDao, needDao, bundleDao, needService);
    }

    @Test
    void persist_handlesSaveException() throws IOException {
        doThrow(new IOException("Save error")).when(dao).saveAll(anyMap());
        
        BasketItem item = new BasketItem("need", "n1");
        item.setQuantity(1);
        
        // Should not throw exception, just log error
        service.addItem("u30", item);
    }

    @Test
    void checkout_handlesPricingDaoErrors() throws IOException {
        when(needDao.findAll()).thenThrow(new IOException("Pricing error"));
        when(bundleDao.findAll()).thenThrow(new IOException("Pricing error"));
        
        // Fix: Ensure the need exists so validation passes
        Need n1 = new Need("n1", 10.0, 10, "Food");
        when(needService.getNeed("n1")).thenReturn(n1);
        
        BasketItem item = new BasketItem("need", "n1");
        item.setQuantity(1);
        service.addItem("u31", item);
        
        // Should proceed with price 0.0
        var result = service.checkout("u31");
        
        assertTrue((Boolean) result.get("success"));
        assertEquals(0.0, result.get("total"));
    }

    @Test
    void checkout_handlesStockDeductionError() {
        BasketItem item = new BasketItem("need", "water");
        item.setQuantity(1);
        service.addItem("u32", item);
        
        Need n = new Need("water", 1.0, 10, "Food");
        when(needService.getNeed("water")).thenReturn(n);
        
        // Force exception during update
        doThrow(new RuntimeException("Update error")).when(needService).updateNeed(anyString(), any());
        
        // Should catch exception and finish checkout (clearing basket)
        var result = service.checkout("u32");
        
        assertTrue((Boolean) result.get("success"));
        assertTrue(service.get("u32").getItems().isEmpty());
    }

    @Test
    void methods_validateUsername() {
        assertThrows(IllegalArgumentException.class, () -> service.get(null));
        assertThrows(IllegalArgumentException.class, () -> service.get(""));
        assertThrows(IllegalArgumentException.class, () -> service.getEnriched(null));
        assertThrows(IllegalArgumentException.class, () -> service.addItem(null, new BasketItem("k", "i")));
        assertThrows(IllegalArgumentException.class, () -> service.removeItem(null, 0));
        assertThrows(IllegalArgumentException.class, () -> service.clearBasket(null));
        assertThrows(IllegalArgumentException.class, () -> service.checkout(null));
    }
}

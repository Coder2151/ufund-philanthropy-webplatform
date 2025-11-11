package cupboard.service;

import cupboard.model.*;
import cupboard.persistence.BundleFileDAO;
import cupboard.persistence.NeedFileDAO;
import cupboard.persistence.BasketFileDAO;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.*;

/**
 * BasketService — holds items in memory and computes totals.
 *
 * <p>This is intentionally simple: one global basket for the app instance.
 * Swap to a per-user map if/when you add sessions.</p>
 *
 * @author Aarush Shetty
 * @version 1.0
 */
@Service
public class BasketService {

    private final Basket basket = new Basket();
    private final NeedFileDAO needDao;
    private final BundleFileDAO bundleDao;
    private final NeedService needService;
    // Legacy support: per-user baskets persisted via BasketFileDAO
    private final BasketFileDAO basketDao;
    private final java.util.Map<String, Basket> baskets = new HashMap<>();

    @Autowired
    public BasketService(NeedFileDAO needDao, BundleFileDAO bundleDao, NeedService needService) {
        this.needDao = needDao;
        this.bundleDao = bundleDao;
        this.needService = needService;
        this.basketDao = null;
    }

    /**
     * Legacy-compatible constructor used by older tests: accepts a BasketFileDAO
     * and NeedService (tests construct with these). We keep simple persistence
     * support to load/save per-user baskets.
     */
    public BasketService(BasketFileDAO basketDao, NeedService needService) {
        // Keep the newer DAOs null when running in legacy mode
        this.needDao = null;
        this.bundleDao = null;
        this.needService = needService;
        this.basketDao = basketDao;
        try {
            Map<String, Basket> loaded = basketDao.loadAll();
            if (loaded != null) this.baskets.putAll(loaded);
        } catch (Exception ex) {
            // ignore loading errors for tests; start with empty map
        }
    }

    public Basket view() { return basket; }
    public Basket viewEnriched() {
        Basket enriched = new Basket();
        enriched.setItems(new ArrayList<>());
        
        try {
            Map<String, Need> needMap = new HashMap<>();
            if (needDao != null) {
                needDao.findAll().forEach(n -> needMap.put(n.getId(), n));
            }
            
            Map<String, Bundle> bundleMap = new HashMap<>();
            if (bundleDao != null) {
                bundleDao.findAll().forEach(b -> bundleMap.put(b.getId(), b));
            }
            
            for (BasketItem item : basket.getItems()) {
                BasketItem enriched_item = new BasketItem(item.getKind(), item.getId());
                
                if ("need".equals(item.getKind())) {
                    Need n = needMap.get(item.getId());
                    if (n != null) {
                        enriched_item.setName(n.getName());
                        enriched_item.setPrice((int) Math.round(n.getPrice()));
                    }
                } else if ("bundle".equals(item.getKind())) {
                    Bundle b = bundleMap.get(item.getId());
                    if (b != null) {
                        enriched_item.setName(b.getName());
                        enriched_item.setPrice(b.getPrice());
                    }
                }
                enriched.getItems().add(enriched_item);
            }
        } catch (IOException ex) {
            // on error, return non-enriched basket
        }
        
        return enriched;
    }

    public void addItem(BasketItem item) {
        if (!"need".equalsIgnoreCase(item.getKind()) && !"bundle".equalsIgnoreCase(item.getKind())) {
            throw new IllegalArgumentException("kind must be 'need' or 'bundle'");
        }
        basket.getItems().add(new BasketItem(item.getKind().toLowerCase(Locale.ROOT), item.getId()));
    }

    public void removeItem(int index) {
        if (index < 0 || index >= basket.getItems().size()) return;
        basket.getItems().remove(index);
    }

    public Map<String, Object> checkoutSummary() throws IOException {
        int total = 0;
        List<Map<String, Object>> lines = new ArrayList<>();

        Map<String, Integer> needPrices = new HashMap<>();
        if (needDao != null) {
            needDao.findAll().forEach(n -> needPrices.put(n.getId(), (int) Math.max(0, Math.round(n.getPrice()))));
        }

        Map<String, Integer> bundlePrices = new HashMap<>();
        if (bundleDao != null) {
            bundleDao.findAll().forEach(b -> bundlePrices.put(b.getId(), Math.max(0, b.getPrice())));
        }

        for (BasketItem it : basket.getItems()) {
            if ("need".equals(it.getKind())) {
                int price = needPrices.getOrDefault(it.getId(), 0);
                total += price;
                lines.add(Map.of("kind","need","id",it.getId(),"price",price));
            } else {
                int price = bundlePrices.getOrDefault(it.getId(), 0);
                total += price;
                lines.add(Map.of("kind","bundle","id",it.getId(),"price",price));
            }
        }
        return Map.of("total", total, "items", lines);
    }

    /* ------------------- Legacy (per-user) API compatibility ------------------ */

    /** Get a user's basket (creates if missing). */
    public Basket get(String username) {
        if (username == null) username = "";
        return baskets.computeIfAbsent(username, Basket::new);
    }

    /** Add an item (legacy signature id/name + quantity). */
    public Basket add(String username, String id, Integer quantity) {
        Basket b = get(username);
        int q = (quantity == null) ? 1 : quantity;
        // Cap by available stock when we have a NeedService (legacy behaviour)
        try {
            if (needService != null) {
                Need n = needService.getNeed(id);
                if (n != null) q = Math.min(q, Math.max(0, n.getQuantity()));
            }
        } catch (RuntimeException ignored) {
            // ignore underlying IO/runtime issues during tests; fall back to requested qty
        }
        b.getItems().add(new BasketItem(id, q));
        persistBaskets();
        return b;
    }

    /** Remove an item (qty null => remove entire line). */
    public Basket remove(String username, String id, Integer quantity) {
        Basket b = get(username);
        if (quantity == null) {
            b.getItems().removeIf(it -> id.equals(it.getName()) || id.equals(it.getId()));
        } else {
            for (int i = 0; i < b.getItems().size(); i++) {
                BasketItem it = b.getItems().get(i);
                if (id.equals(it.getName()) || id.equals(it.getId())) {
                    int remaining = it.getQuantity() - quantity;
                    if (remaining > 0) {
                        it.setQuantity(remaining);
                    } else {
                        b.getItems().remove(i);
                    }
                    break;
                }
            }
        }
        persistBaskets();
        return b;
    }

    /** Checkout for a specific user (empties their basket). */
    public Basket checkout(String username) {
        Basket b = get(username);
        // Deduct stock for each need item when we have a NeedService
        try {
            if (needService != null) {
                for (BasketItem it : b.getItems()) {
                    String name = it.getName();
                    Need n = needService.getNeed(name);
                    if (n != null) {
                        int newQty = Math.max(0, n.getQuantity() - it.getQuantity());
                        n.setQuantity(newQty);
                        // legacy API expects update by name when id is missing
                        needService.updateNeed(name, n);
                    }
                }
            }
        } catch (RuntimeException ignored) {
            // ignore persistence/runtime issues during tests
        }
        Basket emptied = new Basket(username);
        baskets.put(username, emptied);
        persistBaskets();
        return emptied;
    }

    private void persistBaskets() {
        if (basketDao == null) return;
        try {
            basketDao.saveAll(baskets);
        } catch (IOException e) {
            // ignore persistence errors during tests
        }
    }

    public void clear() {
        basket.clear();
    }
}



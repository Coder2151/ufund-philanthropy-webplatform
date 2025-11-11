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
    private static final String DEFAULT_USER = "demo";

    @Autowired
    public BasketService(NeedFileDAO needDao, BundleFileDAO bundleDao, NeedService needService, BasketFileDAO basketDao) {
        this.needDao = needDao;
        this.bundleDao = bundleDao;
        this.needService = needService;
        this.basketDao = basketDao;
        // load persisted baskets if available
        if (this.basketDao != null) {
            try {
                Map<String, Basket> loaded = this.basketDao.loadAll();
                if (loaded != null) this.baskets.putAll(loaded);
            } catch (Exception ex) {
                // ignore loading errors on startup
            }
        }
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
        // choose effective basket: persisted per-user when available, otherwise global
        Basket effective = (basketDao != null) ? get(DEFAULT_USER) : basket;
        
        try {
            Map<String, Need> needMap = new HashMap<>();
            if (needDao != null) {
                needDao.findAll().forEach(n -> needMap.put(n.getId(), n));
            }
            
            Map<String, Bundle> bundleMap = new HashMap<>();
            if (bundleDao != null) {
                bundleDao.findAll().forEach(b -> bundleMap.put(b.getId(), b));
            }
            
            for (BasketItem item : effective.getItems()) {
                BasketItem enriched_item = new BasketItem(item.getKind(), item.getId());
                if ("need".equals(item.getKind())) {
                    Need n = needMap.get(item.getId());
                    if (n != null) {
                        enriched_item.setName(n.getName());
                        enriched_item.setPrice(n.getPrice());
                        // Preserve requested quantity from the basket item when present
                        enriched_item.setQuantity(item.getQuantity() > 0 ? item.getQuantity() : 1);
                    }
                } else if ("bundle".equals(item.getKind())) {
                    Bundle b = bundleMap.get(item.getId());
                    if (b != null) {
                        enriched_item.setName(b.getName());
                        enriched_item.setPrice(b.getPrice());
                        enriched_item.setQuantity(item.getQuantity() > 0 ? item.getQuantity() : 1); // Bundles: default to 1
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
        if (basketDao != null) {
            Basket userBasket = get(DEFAULT_USER);
            BasketItem toAdd = new BasketItem(item.getKind().toLowerCase(Locale.ROOT), item.getId());
            toAdd.setQuantity(item.getQuantity() > 0 ? item.getQuantity() : 1);
            userBasket.getItems().add(toAdd);
            persistBaskets();
        } else {
            BasketItem toAdd = new BasketItem(item.getKind().toLowerCase(Locale.ROOT), item.getId());
            toAdd.setQuantity(item.getQuantity() > 0 ? item.getQuantity() : 1);
            basket.getItems().add(toAdd);
        }
    }

    public void removeItem(int index) {
        Basket effective = (basketDao != null) ? get(DEFAULT_USER) : basket;
        if (index < 0 || index >= effective.getItems().size()) return;
        effective.getItems().remove(index);
        if (basketDao != null) persistBaskets();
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

        Basket effective = (basketDao != null) ? get(DEFAULT_USER) : basket;

        for (BasketItem it : effective.getItems()) {
            if ("need".equals(it.getKind())) {
                int price = needPrices.getOrDefault(it.getId(), 0);
                total += price * Math.max(1, it.getQuantity());
                lines.add(Map.of("kind","need","id",it.getId(),"price",price,"qty",it.getQuantity()));
            } else {
                int price = bundlePrices.getOrDefault(it.getId(), 0);
                total += price * Math.max(1, it.getQuantity());
                lines.add(Map.of("kind","bundle","id",it.getId(),"price",price,"qty",it.getQuantity()));
            }
        }
        return Map.of("total", total, "items", lines);
    }

    /* ------------------- Legacy (per-user) API compatibility ------------------ */

    /** Get a user's basket (creates if missing). */
    public Basket get(String username) {
        if (username == null) username = "";
        return baskets.computeIfAbsent(username, u -> new Basket(u));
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
    /**
     * Checkout for a specific user (empties their basket if all needs are available).
     * If any need is missing or has insufficient quantity, throws an exception with details.
     */
    public Basket checkout(String username) {
        Basket b = get(username);
        List<String> errors = new ArrayList<>();
        List<Need> needsToUpdate = new ArrayList<>();
        // Validate all needs in the basket
        if (needService != null) {
            for (BasketItem it : b.getItems()) {
                if ("need".equalsIgnoreCase(it.getKind())) {
                    Need n = needService.getNeed(it.getId());
                    if (n == null) {
                        errors.add("Need '" + it.getId() + "' no longer exists.");
                    } else if (n.getQuantity() < it.getQuantity()) {
                        errors.add("Not enough quantity for need '" + n.getName() + "' (requested: " + it.getQuantity() + ", available: " + n.getQuantity() + ").");
                    } else {
                        needsToUpdate.add(n);
                    }
                }
            }
        }
        if (!errors.isEmpty()) {
            throw new IllegalStateException(String.join(" ", errors));
        }
        // All needs are available, proceed to deduct stock
        try {
            if (needService != null) {
                for (BasketItem it : b.getItems()) {
                    if ("need".equalsIgnoreCase(it.getKind())) {
                        Need n = needService.getNeed(it.getId());
                        if (n != null) {
                            int newQty = Math.max(0, n.getQuantity() - it.getQuantity());
                            n.setQuantity(newQty);
                            needService.updateNeed(n.getId(), n);
                        }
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

    /**
     * Validate, perform checkout for a specific user and return a summary
     * (total + line items). Throws IllegalStateException if validation fails.
     */
    public Map<String,Object> checkoutAndReturnSummary(String username) {
        Basket b = get(username);
        List<String> errors = new ArrayList<>();
        // Validate
        if (needService != null) {
            for (BasketItem it : b.getItems()) {
                if ("need".equalsIgnoreCase(it.getKind())) {
                    Need n = needService.getNeed(it.getId());
                    if (n == null) {
                        errors.add("Need '" + it.getId() + "' no longer exists.");
                    } else if (n.getQuantity() < it.getQuantity()) {
                        errors.add("Not enough quantity for need '" + n.getName() + "' (requested: " + it.getQuantity() + ", available: " + n.getQuantity() + ").");
                    }
                }
            }
        }
        if (!errors.isEmpty()) {
            throw new IllegalStateException(String.join(" ", errors));
        }

        // Build summary (prices)
        Map<String, Integer> needPrices = new HashMap<>();
        if (needDao != null) {
            try {
                needDao.findAll().forEach(n -> needPrices.put(n.getId(), (int) Math.max(0, Math.round(n.getPrice()))));
            } catch (IOException e) {
                // ignore, fall back to 0 prices
            }
        }
        Map<String, Integer> bundlePrices = new HashMap<>();
        if (bundleDao != null) {
            try {
                bundleDao.findAll().forEach(bb -> bundlePrices.put(bb.getId(), Math.max(0, bb.getPrice())));
            } catch (IOException e) {
                // ignore
            }
        }

        int total = 0;
        List<Map<String,Object>> lines = new ArrayList<>();
        for (BasketItem it : b.getItems()) {
            if ("need".equalsIgnoreCase(it.getKind())) {
                int price = needPrices.getOrDefault(it.getId(), 0);
                total += price * Math.max(1, it.getQuantity());
                lines.add(Map.of("kind","need","id",it.getId(),"price",price,"qty",it.getQuantity()));
            } else {
                int price = bundlePrices.getOrDefault(it.getId(), 0);
                total += price * Math.max(1, it.getQuantity());
                lines.add(Map.of("kind","bundle","id",it.getId(),"price",price,"qty",it.getQuantity()));
            }
        }

        // Deduct stock
        try {
            if (needService != null) {
                for (BasketItem it : b.getItems()) {
                    if ("need".equalsIgnoreCase(it.getKind())) {
                        Need n = needService.getNeed(it.getId());
                        if (n != null) {
                            int newQty = Math.max(0, n.getQuantity() - it.getQuantity());
                            n.setQuantity(newQty);
                            needService.updateNeed(n.getId(), n);
                        }
                    }
                }
            }
        } catch (RuntimeException ignored) {
            // ignore persistence/runtime issues during tests
        }

        // Empty user's basket and persist
        Basket emptied = new Basket(username);
        baskets.put(username, emptied);
        persistBaskets();

        return Map.of("total", total, "items", lines);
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
        Basket effective = (basketDao != null) ? get(DEFAULT_USER) : basket;
        effective.clear();
        if (basketDao != null) persistBaskets();
    }
}



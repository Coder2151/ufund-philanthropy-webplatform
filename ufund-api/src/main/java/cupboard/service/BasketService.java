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
 * BasketService — manages per-user baskets with persistence.
 * Every basket operation requires a username to ensure per-user isolation.
 *
 * @author Aarush Shetty
 * @version 2.0
 */
@Service
public class BasketService {

    private final BasketFileDAO basketDao;
    private final NeedFileDAO needDao;
    private final BundleFileDAO bundleDao;
    private final NeedService needService;
    private final Map<String, Basket> baskets = new HashMap<>();

    @Autowired
    public BasketService(BasketFileDAO basketDao, NeedFileDAO needDao, BundleFileDAO bundleDao, NeedService needService) {
        this.basketDao = basketDao;
        this.needDao = needDao;
        this.bundleDao = bundleDao;
        this.needService = needService;
        
        // Load persisted baskets on startup
        if (basketDao != null) {
            try {
                Map<String, Basket> loaded = basketDao.loadAll();
                if (loaded != null) {
                    baskets.putAll(loaded);
                    System.err.println("DEBUG: Loaded " + loaded.size() + " baskets from disk");
                }
            } catch (IOException e) {
                System.err.println("DEBUG: Error loading baskets: " + e.getMessage());
            }
        }
    }

    /**
     * Legacy constructor for tests.
     */
    public BasketService(BasketFileDAO basketDao, NeedService needService) {
        this.basketDao = basketDao;
        this.needDao = null;
        this.bundleDao = null;
        this.needService = needService;
        
        try {
            Map<String, Basket> loaded = basketDao.loadAll();
            if (loaded != null) baskets.putAll(loaded);
        } catch (IOException e) {
            // ignore
        }
    }

    /**
     * Get or create a basket for a specific user.
     */
    public Basket get(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        return baskets.computeIfAbsent(username, u -> new Basket(u));
    }

    /**
     * Get enriched basket (with name/price details) for a specific user.
     */
    public Basket getEnriched(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        Basket basket = get(username);
        return enrichBasket(basket);
    }

    /**
     * Add an item to a user's basket.
     */
    public void addItem(String username, BasketItem item) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        if (item == null || item.getKind() == null || item.getId() == null) {
            throw new IllegalArgumentException("Item must have kind and id");
        }
        if (item.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        Basket basket = get(username);
        BasketItem toAdd = new BasketItem(item.getKind().toLowerCase(), item.getId());
        toAdd.setQuantity(item.getQuantity());
        basket.getItems().add(toAdd);
        persistBaskets();
    }

    /**
     * Remove an item from a user's basket by index.
     */
    public void removeItem(String username, int index) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        Basket basket = get(username);
        if (index < 0 || index >= basket.getItems().size()) {
            throw new IndexOutOfBoundsException("Invalid item index");
        }
        basket.getItems().remove(index);
        persistBaskets();
    }

    /**
     * Clear all items from a user's basket.
     */
    public void clearBasket(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        Basket basket = get(username);
        basket.clear();
        persistBaskets();
    }

    /**
     * Checkout a user's basket: validate needs availability, deduct stock, and return summary.
     */
    public Map<String, Object> checkout(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }

        Basket basket = get(username);
        if (basket.getItems().isEmpty()) {
            throw new IllegalStateException("Cannot checkout empty basket");
        }

        // Validate all needs are available
        List<String> errors = new ArrayList<>();
        if (needService != null) {
            for (BasketItem item : basket.getItems()) {
                if ("need".equalsIgnoreCase(item.getKind())) {
                    Need need = needService.getNeed(item.getId());
                    if (need == null) {
                        errors.add("Need '" + item.getId() + "' no longer exists");
                    } else if (need.getQuantity() < item.getQuantity()) {
                        errors.add("Insufficient quantity for '" + need.getName() + "'");
                    }
                }
            }
        }
        
        if (!errors.isEmpty()) {
            throw new IllegalStateException(String.join("; ", errors));
        }

        // Build summary with prices
        Map<String, Double> needPrices = new HashMap<>();
        if (needDao != null) {
            try {
                needDao.findAll().forEach(n -> needPrices.put(n.getId(), n.getPrice()));
            } catch (IOException e) {
                System.err.println("Error loading needs for pricing: " + e.getMessage());
            }
        }

        Map<String, Integer> bundlePrices = new HashMap<>();
        if (bundleDao != null) {
            try {
                bundleDao.findAll().forEach(b -> bundlePrices.put(b.getId(), b.getPrice()));
            } catch (IOException e) {
                System.err.println("Error loading bundles for pricing: " + e.getMessage());
            }
        }

        double total = 0;
        int totalQuantity = 0;
        List<Map<String, Object>> items = new ArrayList<>();

        for (BasketItem item : basket.getItems()) {
            double price = 0;
            if ("need".equalsIgnoreCase(item.getKind())) {
                price = needPrices.getOrDefault(item.getId(), 0.0);
            } else if ("bundle".equalsIgnoreCase(item.getKind())) {
                price = bundlePrices.getOrDefault(item.getId(), 0).doubleValue();
            }
            
            total += price * item.getQuantity();
            totalQuantity += item.getQuantity();
            items.add(Map.of(
                "kind", item.getKind(),
                "id", item.getId(),
                "price", price,
                "qty", item.getQuantity()
            ));
        }

        // Deduct stock for needs
        try {
            if (needService != null) {
                for (BasketItem item : basket.getItems()) {
                    System.out.println("Processing basket item: kind=" + item.getKind() + ", id=" + item.getId() + ", qty=" + item.getQuantity());
                    if ("need".equalsIgnoreCase(item.getKind())) {
                        Need need = needService.getNeed(item.getId());
                        if (need != null) {
                            System.out.println("Reducing need " + need.getName() + " by " + item.getQuantity());
                            need.setQuantity(Math.max(0, need.getQuantity() - item.getQuantity()));
                            needService.updateNeed(need.getId(), need);
                        }
                    } else if ("bundle".equalsIgnoreCase(item.getKind())) {
                        // For bundles, deduct quantities of all needs in the bundle
                        Bundle bundle = (bundleDao != null) ? bundleDao.findById(item.getId()).orElse(null) : null;
                        System.out.println("Processing bundle: " + item.getId() + ", found=" + (bundle != null));
                        if (bundle != null && bundle.getContents() != null) {
                            System.out.println("Bundle contents: " + bundle.getContents());
                            // bundle.getContents() is a Map<String, Integer> where key is need name and value is quantity
                            for (Map.Entry<String, Integer> entry : bundle.getContents().entrySet()) {
                                String needName = entry.getKey();
                                int bundleQty = entry.getValue();
                                
                                // Find the need by name and deduct (bundleQty * basketItem.quantity)
                                Need need = findNeedByName(needName);
                                System.out.println("Looking for need by name: " + needName + ", found=" + (need != null) + ", bundleQty=" + bundleQty + ", basketItemQty=" + item.getQuantity());
                                if (need != null) {
                                    int totalToDeduct = bundleQty * item.getQuantity();
                                    System.out.println("Reducing " + need.getName() + " from " + need.getQuantity() + " by " + totalToDeduct);
                                    need.setQuantity(Math.max(0, need.getQuantity() - totalToDeduct));
                                    needService.updateNeed(need.getId(), need);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error deducting stock: " + e.getMessage());
            e.printStackTrace();
        }

        // Empty basket and persist
        basket.clear();
        persistBaskets();

        return Map.of(
            "success", true,
            "total", total,
            "totalQuantity", totalQuantity,
            "items", items
        );
    }

    /**
     * Legacy support: add item with id/name + quantity for backward compatibility.
     */
    public Basket add(String username, String id, Integer quantity) {
        Basket b = get(username);
        int q = (quantity == null) ? 1 : Math.max(1, quantity);
        
        // Cap by available stock when we have a NeedService
        try {
            if (needService != null) {
                Need n = needService.getNeed(id);
                if (n != null) q = Math.min(q, Math.max(0, n.getQuantity()));
            }
        } catch (RuntimeException ignored) {
            // ignore and use requested quantity
        }
        
        b.getItems().add(new BasketItem(id, q));
        persistBaskets();
        return b;
    }

    /**
     * Legacy support: remove item by id for backward compatibility.
     */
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

    /**
     * Legacy support: checkout for backward compatibility.
     */
    public Basket checkoutLegacy(String username) {
        Basket b = get(username);
        
        // Validate
        List<String> errors = new ArrayList<>();
        if (needService != null) {
            for (BasketItem item : b.getItems()) {
                if ("need".equalsIgnoreCase(item.getKind())) {
                    Need need = needService.getNeed(item.getId());
                    if (need == null) {
                        errors.add("Need not found: " + item.getId());
                    } else if (need.getQuantity() < item.getQuantity()) {
                        errors.add("Insufficient quantity for: " + need.getName());
                    }
                }
            }
        }
        
        if (!errors.isEmpty()) {
            throw new IllegalStateException(String.join("; ", errors));
        }

        // Deduct stock
        try {
            if (needService != null) {
                for (BasketItem item : b.getItems()) {
                    if ("need".equalsIgnoreCase(item.getKind())) {
                        Need need = needService.getNeed(item.getId());
                        if (need != null) {
                            need.setQuantity(Math.max(0, need.getQuantity() - item.getQuantity()));
                            needService.updateNeed(need.getId(), need);
                        }
                    }
                }
            }
        } catch (RuntimeException ignored) {
            // ignore
        }

        Basket emptied = new Basket(username);
        baskets.put(username, emptied);
        persistBaskets();
        return emptied;
    }

    /**
     * Enrich a basket with name/price details from DAOs.
     */
    private Basket enrichBasket(Basket basket) {
        Basket enriched = new Basket();
        enriched.setUsername(basket.getUsername());
        enriched.setItems(new ArrayList<>());

        try {
            // Load all needs and bundles for enrichment
            Map<String, Need> needMap = new HashMap<>();
            if (needDao != null) {
                needDao.findAll().forEach(n -> needMap.put(n.getId(), n));
            }

            Map<String, Bundle> bundleMap = new HashMap<>();
            if (bundleDao != null) {
                bundleDao.findAll().forEach(b -> bundleMap.put(b.getId(), b));
            }

            // Enrich each item
            for (BasketItem item : basket.getItems()) {
                BasketItem enrichedItem = new BasketItem(item.getKind(), item.getId());
                enrichedItem.setQuantity(item.getQuantity());

                if ("need".equalsIgnoreCase(item.getKind())) {
                    Need need = needMap.get(item.getId());
                    if (need != null) {
                        enrichedItem.setName(need.getName());
                        enrichedItem.setPrice(need.getPrice());
                    }
                } else if ("bundle".equalsIgnoreCase(item.getKind())) {
                    Bundle bundle = bundleMap.get(item.getId());
                    if (bundle != null) {
                        enrichedItem.setName(bundle.getName());
                        enrichedItem.setPrice(bundle.getPrice());
                    }
                }

                enriched.getItems().add(enrichedItem);
            }
        } catch (IOException e) {
            System.err.println("Error enriching basket: " + e.getMessage());
            // Return non-enriched basket on error
            return basket;
        }

        return enriched;
    }

    /**
     * Persist all baskets to disk.
     */
    private void persistBaskets() {
        if (basketDao == null) return;
        try {
            basketDao.saveAll(baskets);
        } catch (IOException e) {
            System.err.println("Error persisting baskets: " + e.getMessage());
        }
    }

    /**
     * Find a need by name (used for bundle content deduction).
     */
    private Need findNeedByName(String name) {
        if (needDao == null) return null;
        try {
            for (Need n : needDao.findAll()) {
                if (name.equalsIgnoreCase(n.getName())) {
                    return n;
                }
            }
        } catch (IOException e) {
            System.err.println("Error finding need by name: " + e.getMessage());
        }
        return null;
    }
}

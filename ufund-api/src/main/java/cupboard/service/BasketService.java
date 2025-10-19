package cupboard.service;

import java.io.IOException;
import java.util.*;

import org.springframework.stereotype.Service;

import cupboard.model.Basket;
import cupboard.model.BasketItem;
import cupboard.model.Need;
import cupboard.persistence.BasketFileDAO;

/**
 * Service that manages helper funding baskets and coordinates checkout.
 *
 * <p>Baskets are stored in memory and persisted to disk via
 * {@link BasketFileDAO}. Quantities added to the basket are capped by
 * current available stock in the cupboard.</p>
 *
 * <p>On checkout, the selected quantities are deducted from needs managed by
 * {@link NeedService}, and the basket is then cleared.</p>
 *
 * <p>All methods are synchronized to keep the MVP simple and thread-safe.</p>
 *
 * @author Aarush Shetty
 * @version 1.0
 */
@Service
public class BasketService {

    private final BasketFileDAO basketDAO;
    private final NeedService needService;
    private final Map<String, Basket> baskets = new HashMap<>();

    /**
     * Creates a new service and loads existing baskets from disk.
     *
     * @param basketDAO DAO used for persistence
     * @param needService service used to read and update stock
     */
    public BasketService(BasketFileDAO basketDAO, NeedService needService) {
        this.basketDAO = basketDAO;
        this.needService = needService;
        try {
            baskets.putAll(basketDAO.loadAll());
        } catch (IOException ignored) {
            // If file is missing or unreadable, start with an empty store.
        }
    }

    /**
     * Gets or creates a basket for the given user.
     *
     * @param username basket owner
     * @return current basket (never null)
     */
    public synchronized Basket get(String username) {
        return baskets.computeIfAbsent(username, Basket::new);
    }

    /**
     * Adds quantity of a need to the user's basket.
     * The quantity is capped by available stock; non-positive inputs default to 1.
     *
     * @param username basket owner
     * @param needName need name
     * @param qty requested quantity (nullable)
     * @return updated basket
     */
    public synchronized Basket add(String username, String needName, Integer qty) {
        int addQty = (qty == null || qty <= 0) ? 1 : qty;

        Need need = needService.getNeed(needName);
        if (need == null || need.getQuantity() <= 0) {
            return get(username);
        }

        int allowed = Math.min(addQty, need.getQuantity());
        Basket b = get(username);

        Optional<BasketItem> line = b.getItems().stream()
                .filter(it -> it.getName().equals(needName))
                .findFirst();

        if (line.isPresent()) {
            BasketItem item = line.get();
            item.setQuantity(item.getQuantity() + allowed);
        } else {
            b.getItems().add(new BasketItem(needName, allowed));
        }

        persist();
        return b;
    }

    /**
     * Removes quantity of a need from the user's basket, or removes the line
     * completely if the quantity is null or greater than/equal to the current amount.
     *
     * @param username basket owner
     * @param needName need name to remove
     * @param qtyOrNull amount to remove, or null to remove the whole line
     * @return updated basket
     */
    public synchronized Basket remove(String username, String needName, Integer qtyOrNull) {
        Basket b = get(username);

        Iterator<BasketItem> it = b.getItems().iterator();
        while (it.hasNext()) {
            BasketItem item = it.next();
            if (item.getName().equals(needName)) {
                if (qtyOrNull == null || qtyOrNull >= item.getQuantity()) {
                    it.remove();
                } else {
                    item.setQuantity(item.getQuantity() - qtyOrNull);
                }
                break;
            }
        }

        persist();
        return b;
    }

    /**
     * Deducts each basket line from the cupboard stock and clears the basket.
     * Missing needs are ignored to keep the flow simple for the MVP.
     *
     * @param username basket owner
     * @return the emptied basket
     */
    public synchronized Basket checkout(String username) {
        Basket b = get(username);

        for (BasketItem item : b.getItems()) {
            Need n = needService.getNeed(item.getName());
            if (n != null) {
                int newQty = Math.max(0, n.getQuantity() - item.getQuantity());
                n.setQuantity(newQty);
                // Persist the stock change through the service API
                needService.updateNeed(n.getName(), n);
            }
        }

        b.getItems().clear();
        persist();
        return b;
    }

    /** Saves baskets to disk, ignoring I/O errors for the MVP. */
    private void persist() {
        try {
            basketDAO.saveAll(baskets);
        } catch (IOException ignored) {
            // In the MVP we do not fail the request on persistence errors.
        }
    }
}

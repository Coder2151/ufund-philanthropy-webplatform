package cupboard.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A helper's funding basket holding zero or more {@link BasketItem}s.
 *
 * <p>The basket is keyed by <code>username</code>. Items are stored in a
 * simple list for clarity in the MVP.</p>
 *
 * @author CJ Refsnider
 * @version 1.0
 */
public class Basket {
    private String username;
    private List<BasketItem> items = new ArrayList<>();

    /** No-args constructor for JSON frameworks. */
    public Basket() {}

    /**
     * Creates a basket for a specific user.
     *
     * @param username the owner's username
     */
    public Basket(String username) {
        this.username = username;
    }

    /** @return basket owner username */
    public String getUsername() { return username; }

    /** @param username basket owner username */
    public void setUsername(String username) { this.username = username; }

    /** @return mutable list of items in the basket */
    public List<BasketItem> getItems() { return items; }

    /** @param items replaces basket contents */
    public void setItems(List<BasketItem> items) { this.items = items; }
}

package cupboard.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple in-memory basket for a sessionless demo (one basket for the app).
 * For real auth/sessions, this would be keyed per user.
 *
 * @author Aarush Shetty
 * @version 1.0
 */
public class Basket {
    private String username;
    private List<BasketItem> items = new ArrayList<>();

    /** No-args constructor for JSON frameworks. */
    public Basket() {}

    /** Creates a basket for a specific user. */
    public Basket(String username) { this.username = username; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public List<BasketItem> getItems() { return items; }
    public void setItems(List<BasketItem> items) { this.items = items; }

    public void clear() { items.clear(); }
}

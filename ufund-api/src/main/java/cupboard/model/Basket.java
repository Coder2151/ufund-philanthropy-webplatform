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
    private final List<BasketItem> items = new ArrayList<>();

    public List<BasketItem> getItems() { return items; }
    public void clear() { items.clear(); }
}

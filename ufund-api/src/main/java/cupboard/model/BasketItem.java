package cupboard.model;

/**
 * A single line item in a helper's funding basket.
 *
 * <p>Each item references a need by name and the quantity the helper
 * intends to fund during checkout.</p>
 *
 * @author CJ Refsnider
 * @version 1.0
 */
public class BasketItem {
    private String name;
    private int quantity;

    /** No-args constructor for JSON frameworks. */
    public BasketItem() {}

    /**
     * Creates a new basket item.
     *
     * @param name need name
     * @param quantity number of units for this need
     */
    public BasketItem(String name, int quantity) {
        this.name = name;
        this.quantity = quantity;
    }

    /** @return need name */
    public String getName() { return name; }

    /** @param name need name */
    public void setName(String name) { this.name = name; }

    /** @return quantity selected for this need */
    public int getQuantity() { return quantity; }

    /** @param quantity number of units */
    public void setQuantity(int quantity) { this.quantity = quantity; }
}

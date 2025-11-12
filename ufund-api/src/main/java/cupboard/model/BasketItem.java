package cupboard.model;

/**
 * Discriminated union representing either a Need or a Bundle in the basket.
 *
 * @author Aarush Shetty
 * @version 1.0
 */
public class BasketItem {
    private String kind; // "need" or "bundle"
    private String id;   // needId or bundleId

    // Legacy fields for older code/tests
    private String name;
    private Integer quantity;  // Use Integer so it can be null if not provided
    private double price;   // price of the item (for enriched basket display)

    public BasketItem() {}
    public BasketItem(String kind, String id) { this.kind = kind; this.id = id; }

    // Legacy constructor used by tests: BasketItem(String name, int quantity)
    public BasketItem(String name, int quantity) {
        this.kind = "need";
        this.id = name;
        this.name = name;
        this.quantity = quantity;
    }

    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }

    public String getId() { return (id != null) ? id : name; }
    public void setId(String id) { this.id = id; }

    // Legacy getters used by tests
    public String getName() { return (name != null) ? name : id; }
    public int getQuantity() { return (quantity != null) ? quantity : 1; }  // Default to 1 if not specified
    public double getPrice() { return price; }

    public void setName(String name) { this.name = name; this.id = name; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setPrice(double price) { this.price = price; }
}

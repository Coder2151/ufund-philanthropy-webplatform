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

    public BasketItem() {}
    public BasketItem(String kind, String id) { this.kind = kind; this.id = id; }

    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}

package cupboard.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a community need item in the UFund cupboard system.
 *
 * <p>A Need models an item that community members can request or donate,
 * containing essential information about the item's identity, cost,
 * available quantity, and categorization.</p>
 *
 * <p>v1.1 — Added {@code categories}, {@code priority}, and {@code neededBy} fields
 * to support Sprint 3 features (filtering, sorting by urgency/date).</p>
 *
 * @author Alan Wheeler
 * @updated RG Stracks
 * @version 1.1
 */
public class Need 
{

    // --- Existing core fields (kept) ---
    private String id;
    private String name;
    private String type;      // e.g., "Clothing", "Food", etc.
    private double price;        // using double to represent cost in dollars
    private int quantity;

    // --- New fields for Sprint 3 ---
    private List<String> categories; // multiple allowed; never null in memory
    private Priority priority;       // CRITICAL, HIGH, MEDIUM (default MEDIUM)
    private String neededBy;         // ISO-8601 yyyy-MM-dd or null
    private String description;      // Optional description for the need

    /** No-args ctor for JSON frameworks. Initializes defaults. */
    public Need() 
    {
        this.categories = new ArrayList<>();
        this.priority = Priority.MEDIUM;
        this.neededBy = null;
        this.description = null;
    }

    // ---- Getters / Setters ----

    /** @return unique identifier of the need */
    public String getId() 
    { 
        return id; 
    }

    /** @param id unique identifier */
    public void setId(String id) 
    { 
        this.id = id; 
    }

    /** @return display name of the need */
    public String getName() 
    { 
        return name; 
    }

    /** @param name display name */
    public void setName(String name) 
    { 
        this.name = name; 
    }

    /** @return need type (legacy single category) */
    public String getType() 
    { 
        return type; 
    }

    /** @param type legacy single type label */
    public void setType(String type) 
    { 
        this.type = type;
    }

    /** @return price (units consistent with UI) */
    public double getPrice() 
    { 
        return price;
    }

    /** @param price non-negative price */
    public void setPrice(double price) 
    { 
        this.price = Math.max(0.0, price); 
    }

    // Legacy accessors for older code/tests that used 'cost' as double
    public double getCost() { return getPrice(); }
    public void setCost(double cost) { setPrice(cost); }

    // Legacy constructor compatibility: Need(String name, double cost, int quantity, String type)
    public Need(String name, double cost, int quantity, String type) {
        this();
        this.id = name;  // Use name as ID for backward compatibility
        this.name = name;
        this.price = Math.max(0.0, cost);
        this.quantity = Math.max(0, quantity);
        this.type = type;
    }

    /** @return available quantity */
    public int getQuantity() 
    { 
        return quantity; 
    }

    /** @param quantity non-negative quantity */
    public void setQuantity(int quantity)
    { 
        this.quantity = Math.max(0, quantity); 
    }

    /** @return list of categories (never null) */
    public List<String> getCategories() 
    { 
        return categories; 
    }
    /** @param categories categories (null becomes empty list) */
    public void setCategories(List<String> categories) 
    {
        this.categories = (categories == null) ? new ArrayList<>() : new ArrayList<>(categories);
    }

    /** @return priority (never null) */
    public Priority getPriority() 
    { 
        return (priority == null) ? Priority.MEDIUM : priority;
    }

    /** @param priority priority (null defaults to MEDIUM) */
    public void setPriority(Priority priority) 
    {
        this.priority = (priority == null) ? Priority.MEDIUM : priority;
    }

    /**
     * Optional date by which this need is most urgent.
     * <p>Stores ISO-8601 (yyyy-MM-dd) or null.</p>
     * @return date string or null
     */
    public String getNeededBy() { return neededBy; }

    /**
     * Sets needed-by date as ISO-8601 yyyy-MM-dd, or null/blank to clear.
     * Silently ignores invalid formats to be resilient to old data.
     * Prefer validating earlier in controllers/services.
     */
    public void setNeededBy(String neededBy)
     {

        if (neededBy == null || neededBy.isBlank()) 
        {
            this.neededBy = null;
            return;
        }

        try
        {
            LocalDate.parse(neededBy.trim());
            this.neededBy = neededBy.trim();
        } 
        
        catch (DateTimeParseException ex) 
        {
            // keep null to avoid breaking old data
            this.neededBy = null;
        }
    }

    /**
     * Optional description for this need.
     * @return description or null
     */
    public String getDescription() { return description; }

    /**
     * Sets description for this need.
     * @param description the description text
     */
    public void setDescription(String description) { this.description = description; }
}
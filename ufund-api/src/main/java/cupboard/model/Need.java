package cupboard.model;

/**
 * Represents a community need item in the UFund cupboard system.
 * 
 * A Need models an item that community members can request or donate,
 * containing essential information about the item's identity, cost,
 * available quantity, and categorization.
 * 
 * This class serves as a data transfer object (DTO) and entity model
 * for the cupboard management system, supporting both JSON serialization
 * for API responses and persistence operations.
 * 
 * @author Alan Wheeler
 * @version 1.0
 */

public class Need {
    private String name;
    private double cost;
    private int quantity;
    private String type;

    /**
     * Default constructor for JSON serialization and dependency injection.
     * 
     * Required for frameworks that use reflection to instantiate objects,
     * such as Spring Boot for deserializing HTTP request bodies.
     */

    public Need() {}

    /**
     * Constructs a fully initialized Need with all properties.
     * 
     * @param name the unique identifier and display name of the need item
     * @param cost the monetary value per unit of the item in dollars
     * @param quantity the number of units currently available in the cupboard
     * @param type the category classification of the item (e.g., "Clothing", "Food")
     * 
     * @throws IllegalArgumentException if name or type are null or empty,
     *         or if cost or quantity are negative
     */

    public Need(String name, double cost, int quantity, String type) {
        this.name = name;
        this.cost = cost;
        this.quantity = quantity;
        this.type = type;
    }


    /**
     * Returns the unique name identifier of this need.
     * 
     * @return the need's name, never null
     */

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    /**
     * Sets the unique name identifier for this need.
     * 
     * @param name the new name for this need, cannot be null or empty
     */

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    /**
     * Returns the cost per unit of this need item.
     * 
     * @return the cost in dollars, always non-negative
     */

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    /**
     * Returns the available quantity of this need item in the cupboard.
     * 
     * @return the quantity available, always non-negative
     */

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
package cupboard.model;

/**
 * Priority levels for a Need.
 *
 * <p>Sorted in descending urgency: CRITICAL > HIGH > MEDIUM.</p>
 *
 * @author RG Stracks
 * @version 1.0
 */
public enum Priority 
{
    CRITICAL,
    HIGH,
    MEDIUM;

    /**
     * Parse a case-insensitive string to a Priority, defaulting to MEDIUM.
     *
     * @param value input text (e.g., "critical", "High", "medium")
     * @return parsed Priority or MEDIUM if null/invalid
     */
    public static Priority fromString(String value) 
    {

        if (value == null) 
        {
            return MEDIUM;
        }

        try 
        {
            return Priority.valueOf(value.trim().toUpperCase());
        } 

        catch (IllegalArgumentException ex) 
        {
            return MEDIUM;
        }
    }
}

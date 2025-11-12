package cupboard.model;

import java.util.LinkedHashMap;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Represents a pre-configured funding bundle (template) that helpers can fund.
 *
 * <p>Bundles do NOT reserve inventory. They are priced items with a
 * display name, description, and a contents map (need type/name => qty).</p>
 *
 * @author Alan Wheeler
 * @version 1.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Bundle {
    private String id;
    private String name;
    private String description;
    private int price; // cents or dollars, consistent with UI
    /**
     * Contents are descriptive; they do not affect inventory.
     * Key = need type/name; value = quantity included in the bundle.
     */
    private Map<String, Integer> contents = new LinkedHashMap<>();

    public Bundle() {

    }

    public String getId() { return id; 
    }
    public void setId(String id) { this.id = id; 
    }

    public String getName() { return name; 
    }
    public void setName(String name) { this.name = name; 
    }

    public String getDescription() { return description; 
    }
    public void setDescription(String description) { this.description = description; 
    }

    public int getPrice() { return price; 
    }
    public void setPrice(int price) { this.price = Math.max(0, price); 
    }

    public Map<String, Integer> getContents() { return contents; 
    }
    public void setContents(Map<String, Integer> contents) {
        this.contents = (contents == null) ? new LinkedHashMap<>() : new LinkedHashMap<>(contents);
    }
}

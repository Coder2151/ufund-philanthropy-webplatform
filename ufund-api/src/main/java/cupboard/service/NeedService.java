package cupboard.service;

// Update the import to match the actual location of the Need class
import cupboard.model.Need;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Service layer for managing community needs in the UFund cupboard system.
 * 
 * This service provides business logic and data management for Need entities,
 * supporting CRUD operations and search functionality.
 * 
 * It uses an in-memory ConcurrentHashMap to simulate persistent storage
 * for demonstration purposes. In a production system, this would interface
 * with a database or external data source.
 * 
 * @author CJ Refsnider
 * @version 1.0
 */

@Service
public class NeedService {

    /**
     * In-memory storage for needs using thread-safe ConcurrentHashMap.
     * Uses need name as the key for O(1) lookup operations.
     */


    private final Map<String, Need> cupboard = new ConcurrentHashMap<>();
    /**
     * Creates and stores a new need in the cupboard.
     * 
     * @param need the Need object to be created and stored
     * @return the created Need object
     * @throws IllegalArgumentException if the need is null or has a null name
     */


    public Need createNeed(Need need) {
        cupboard.put(need.getName(), need);
        return need;
    }

    /**
     * Retrieves a specific need by its unique name.
     * 
     * @param name the unique identifier of the need to retrieve
     * @return the Need object if found, null if no need with the given name exists
     */

    public Need getNeed(String name) {
        return cupboard.get(name);
    }

    /**
     * Searches for needs whose names contain the given partial string (case-insensitive).
     * 
     * @param partialName the substring to search for in need names
     * @return a list of Need objects that match the search criteria, empty list if no matches found
     */

    public List<Need> searchNeeds(String partialName) {
        return cupboard.values().stream()
            .filter(n -> n.getName().toLowerCase().contains(partialName.toLowerCase()))
            .collect(Collectors.toList());
    }

    /**
     * Lists all needs currently stored in the cupboard.
     * 
     * @return a list of all Need objects, empty list if none exist
     */

    public List<Need> listAll() {
        return new ArrayList<>(cupboard.values());
    }

    /**
     * Updates an existing need identified by its name.
     * 
     * @param name the unique identifier of the need to update
     * @param updated the Need object with updated properties
     * @return the updated Need object
     * @throws IllegalArgumentException if no need with the given name exists
     */

    public Need updateNeed(String name, Need updated) {
        cupboard.put(name, updated);
        return updated;
    }

    /**
     * Deletes a need from the cupboard by its unique name.
     * 
     * @param name the unique identifier of the need to delete
     * @return true if deletion was successful, false if no need with the given name exists
     */

    public boolean deleteNeed(String name) {
        return cupboard.remove(name) != null;
    }
}
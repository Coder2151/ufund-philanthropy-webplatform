package cupboard.service;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import cupboard.model.Need;
import cupboard.persistence.NeedFileDAO;

/**
 * Service providing in-memory management of {@link Need} entities.
 *
 * <p>This implementation keeps a map of needs keyed by name, and uses
 * {@link NeedFileDAO} to load existing data at startup and save data
 * after each mutation.</p>
 *
 * <p>Public API supports simple CRUD and case-insensitive search.</p>
 *
 * @author Aarush Shetty
 * @version 1.0
 */
@Service
public class NeedService {

    private final NeedFileDAO needDAO;
    private final Map<String, Need> needs = new HashMap<>();

    /**
     * Creates a new service and preloads needs from disk.
     *
     * @param needDAO file DAO for persistence
     */
    public NeedService(NeedFileDAO needDAO) {
        this.needDAO = needDAO;
        try {
            for (Need n : needDAO.loadAll()) {
                needs.put(n.getName(), n);
            }
        } catch (IOException ignored) {
            // If file is missing or unreadable, start with an empty store.
        }
    }

    /**
     * Creates a new need. If a need with the same name exists, it is replaced.
     *
     * @param need need to create
     * @return the saved need
     */
    public synchronized Need createNeed(Need need) {
        needs.put(need.getName(), need);
        persist();
        return need;
    }

    /**
     * Retrieves a need by name.
     *
     * @param name unique need name
     * @return the need, or {@code null} if not found
     */
    public synchronized Need getNeed(String name) {
        return needs.get(name);
    }

    /**
     * Finds needs whose names contain the given query (case-insensitive).
     *
     * @param partialName substring to search for
     * @return list of matching needs; empty if none found
     */
    public synchronized List<Need> searchNeeds(String partialName) {
        String q = partialName == null ? "" : partialName.toLowerCase();
        return needs.values().stream()
                .filter(n -> n.getName() != null && n.getName().toLowerCase().contains(q))
                .sorted(Comparator.comparing(Need::getName))
                .collect(Collectors.toList());
    }

    /**
     * Returns all needs in name order.
     *
     * @return list of needs
     */
    public synchronized List<Need> listAll() {
        return needs.values().stream()
                .sorted(Comparator.comparing(Need::getName))
                .collect(Collectors.toList());
    }

    /**
     * Updates an existing need by name.
     *
     * @param name    name of the need to update
     * @param updated replacement data
     * @return the updated need, or {@code null} if the target did not exist
     */
    public synchronized Need updateNeed(String name, Need updated) {
        if (!needs.containsKey(name)) {
            return null;
        }
        needs.put(name, updated);
        persist();
        return updated;
    }

    /**
     * Deletes a need by name.
     *
     * @param name unique need name
     * @return {@code true} if a need was removed; {@code false} otherwise
     */
    public synchronized boolean deleteNeed(String name) {
        boolean removed = needs.remove(name) != null;
        if (removed) {
            persist();
        }
        return removed;
    }

    /** Saves the current in-memory needs to disk, ignoring I/O errors for MVP. */
    private void persist() {
        try {
            needDAO.saveAll(new ArrayList<>(needs.values()));
        } catch (IOException ignored) {
            // In the MVP we do not fail the request on persistence errors.
        }
    }
}

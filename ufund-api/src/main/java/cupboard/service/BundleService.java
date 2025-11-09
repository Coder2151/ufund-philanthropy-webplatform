package cupboard.service;

import cupboard.model.Bundle;
import cupboard.persistence.BundleFileDAO;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Business logic for Bundles.
 *
 * <p>Validates inputs and delegates persistence to the DAO.</p>
 *
 * @author <your>
 * @version 1.0
 */
@Service
public class BundleService {

    private final BundleFileDAO dao;

    public BundleService(BundleFileDAO dao) {
        this.dao = dao;
    }

    public List<Bundle> list() throws IOException {
        return dao.findAll();
    }

    public Optional<Bundle> get(String id) throws IOException {
        return dao.findById(id);
    }

    public Bundle upsert(Bundle b) throws IOException {
        normalize(b);
        validate(b);
        dao.upsert(b);
        return b;
    }

    public boolean delete(String id) throws IOException {
        return dao.delete(id);
    }

    private void normalize(Bundle b) {
        if (b.getName() != null) b.setName(b.getName().trim());
        if (b.getDescription() != null) b.setDescription(b.getDescription().trim());
        if (b.getContents() == null) b.setContents(Map.of());
        if (b.getId() != null) b.setId(b.getId().trim());
    }

    private void validate(Bundle b) {
        if (b.getId() == null || b.getId().isBlank()) {
            throw new IllegalArgumentException("Bundle id is required.");
        }
        if (b.getName() == null || b.getName().isBlank()) {
            throw new IllegalArgumentException("Bundle name is required.");
        }
        if (b.getPrice() < 0) {
            throw new IllegalArgumentException("Bundle price must be non-negative.");
        }
        for (var e : b.getContents().entrySet()) {
            if (e.getKey() == null || e.getKey().isBlank() || e.getValue() == null || e.getValue() <= 0) {
                throw new IllegalArgumentException("Bundle contents must have positive quantities and non-empty names.");
            }
        }
    }
}

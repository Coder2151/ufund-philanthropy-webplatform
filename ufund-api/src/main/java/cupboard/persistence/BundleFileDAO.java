package cupboard.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import cupboard.model.Bundle;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * File-backed DAO for Bundle entities.
 *
 * @author Alan Wheeler
 * @version 1.0
 */
@Component
public class BundleFileDAO {

    private final ObjectMapper mapper = new ObjectMapper();
    private final File file;

    public BundleFileDAO(@Value("${data.bundles.file:./data/bundles.json}") String path) {
        this.file = new File(path);
    }

    public synchronized List<Bundle> findAll() throws IOException {
        if (!file.exists()) return new ArrayList<>();
        return mapper.readValue(file, new TypeReference<List<Bundle>>() {});
    }

    public synchronized Optional<Bundle> findById(String id) throws IOException {
        return findAll().stream().filter(b -> Objects.equals(id, b.getId())).findFirst();
    }

    public synchronized void saveAll(List<Bundle> bundles) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        mapper.writeValue(file, bundles);
    }

    public synchronized void upsert(Bundle b) throws IOException {
        List<Bundle> all = findAll();
        boolean replaced = false;
        for (int i = 0; i < all.size(); i++) {
            if (Objects.equals(all.get(i).getId(), b.getId())) {
                all.set(i, b);
                replaced = true;
                break;
            }
        }
        if (!replaced) all.add(b);
        saveAll(all);
    }

    public synchronized boolean delete(String id) throws IOException {
        List<Bundle> all = findAll();
        boolean removed = all.removeIf(b -> Objects.equals(b.getId(), id));
        if (removed) saveAll(all);
        return removed;
    }
}

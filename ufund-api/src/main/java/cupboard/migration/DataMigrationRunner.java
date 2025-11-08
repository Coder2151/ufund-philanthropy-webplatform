package cupboard.migration;

import cupboard.model.Need;
import cupboard.model.Priority;
import cupboard.persistence.NeedFileDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Performs idempotent data migrations on application startup.
 *
 * v2 migration: defaults for new Need fields (categories, priority, neededBy)
 * and creation of bundles.json if missing.
 *
 * @author Aarush Shetty
 * @version 1.0
 */
@Component
public class DataMigrationRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataMigrationRunner.class);

    private final NeedFileDAO needDao;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${data.needs.file:./data/needs.json}")
    private String needsPath;

    @Value("${data.bundles.file:./data/bundles.json}")
    private String bundlesPath;

    public DataMigrationRunner(NeedFileDAO needDao) {
        this.needDao = needDao;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Schema version = {}", SchemaMetadata.SCHEMA_VERSION);

        // v2 — backfill Need fields
        List<Need> needs = new ArrayList<>();
        try {
            needs = needDao.findAll();
        } catch (Exception e) {
            log.warn("Could not read needs for migration (will treat as empty): {}", e.getMessage());
        }

        boolean changed = false;
        for (Need n : needs) {
            // categories
            if (n.getCategories() == null) {
                n.setCategories(new ArrayList<>());
                changed = true;
            }
            // priority
            if (n.getPriority() == null) {
                n.setPriority(Priority.MEDIUM);
                changed = true;
            }
            // neededBy is optional; leave null if missing/invalid
        }
        if (changed) {
            needDao.saveAll(needs);
            log.info("Migrated needs.json -> added defaults to {} entries", needs.size());
        } else {
            log.info("No Need defaults required.");
        }

        // Ensure bundles.json exists
        File bundlesFile = new File(bundlesPath);
        if (!bundlesFile.exists()) {
            File parent = bundlesFile.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            Files.writeString(bundlesFile.toPath(), "[]");
            log.info("Created empty bundles.json at {}", bundlesFile.getAbsolutePath());
        } else {
            log.info("bundles.json present at {}", bundlesFile.getAbsolutePath());
        }
    }
}

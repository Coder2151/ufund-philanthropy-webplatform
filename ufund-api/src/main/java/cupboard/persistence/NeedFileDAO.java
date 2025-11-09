package cupboard.persistence;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import cupboard.model.Need;
import cupboard.model.Priority;

/**
 * File-backed DAO for Need entities.
 *
 * <p>v1.1 — Added basic filter/sort helpers for categories, search, and priority/date.</p>
 *
 * @author CJ Refsnider
 * @version 1.1
 */
@Component
public class NeedFileDAO {

    private final ObjectMapper mapper;
    private final File file;

    @Autowired
    public NeedFileDAO(@Value("${data.needs.file:./data/needs.json}") String path) {
        this.mapper = new ObjectMapper();
        this.file = new File(path);
    }

    /**
     * Legacy/test-friendly constructor used by older tests which construct the DAO
     * with an explicit ObjectMapper.
     */
    public NeedFileDAO(ObjectMapper mapper, String path) {
        this.mapper = mapper == null ? new ObjectMapper() : mapper;
        this.file = new File(path);
    }

    /**
     * Reads all needs from disk. Returns empty list if missing.
     */
    public synchronized List<Need> findAll() throws IOException {
        if (!file.exists()) {
            return new ArrayList<>();
        }
        return mapper.readValue(file, new TypeReference<List<Need>>() {});
    }

    /**
     * Writes all needs to disk, creating directories as needed.
     */
    public synchronized void saveAll(List<Need> needs) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        mapper.writeValue(file, needs);
    }

    /**
     * Convenience filter/sort helper used by NeedService.
     *
     * @param search optional case-insensitive contains on name/type
     * @param categories optional category filter (any-match)
     * @param sort one of "priorityDesc" (default) or "neededByAsc"
     */
    public List<Need> filterAndSort(String search, List<String> categories, String sort) throws IOException {
        final String needle = (search == null) ? "" : search.trim().toLowerCase(Locale.ROOT);
        final Set<String> categorySet = (categories == null) ? Set.of() :
                categories.stream()
                          .filter(Objects::nonNull)
                          .map(s -> s.trim().toLowerCase(Locale.ROOT))
                          .filter(s -> !s.isBlank())
                          .collect(Collectors.toSet());

        List<Need> all = findAll();

        // Filter by search (name or legacy type)
        List<Need> filtered = all.stream().filter(n -> {
            boolean ok = true;
            if (!needle.isEmpty()) {
                String hay = ((n.getName() == null ? "" : n.getName()) + " " +
                              (n.getType() == null ? "" : n.getType()))
                              .toLowerCase(Locale.ROOT);
                ok = hay.contains(needle);
            }
            // Filter by categories (any-match)
            if (ok && !categorySet.isEmpty()) {
                List<String> cats = (n.getCategories() == null) ? List.of() : n.getCategories();
                boolean any = cats.stream()
                                  .filter(Objects::nonNull)
                                  .map(s -> s.trim().toLowerCase(Locale.ROOT))
                                  .anyMatch(categorySet::contains);
                ok = any;
            }
            return ok;
        }).collect(Collectors.toList());

        // Sort
        Comparator<Need> byPriorityDesc = Comparator
                .comparing((Need n) -> n.getPriority() == null ? Priority.MEDIUM : n.getPriority(),
                           (a, b) -> Integer.compare(rank(b), rank(a))); // reverse
        Comparator<Need> byNeededByAsc = Comparator
                .comparing((Need n) -> n.getNeededBy(), NullsLastComparator.STRING_DATE_ASC);

        if ("neededByAsc".equalsIgnoreCase(sort)) {
            filtered.sort(byNeededByAsc.thenComparing(byPriorityDesc));
        } else {
            filtered.sort(byPriorityDesc.thenComparing(byNeededByAsc));
        }

        return filtered;
    }

    private static int rank(Priority p) {
        return switch (p == null ? Priority.MEDIUM : p) {
            case CRITICAL -> 3;
            case HIGH -> 2;
            case MEDIUM -> 1;
        };
    }

    /**
     * Small helper to sort ISO-8601 strings (yyyy-MM-dd), nulls last.
     */
    private static final class NullsLastComparator {
        private static final Comparator<String> STRING_DATE_ASC = (a, b) -> {
            if (a == null && b == null) return 0;
            if (a == null) return 1;
            if (b == null) return -1;
            return a.compareTo(b);
        };
    }
}

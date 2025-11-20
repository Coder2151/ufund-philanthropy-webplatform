package cupboard.service;

import cupboard.model.Need;
import cupboard.model.Priority;
import cupboard.persistence.NeedFileDAO;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Business logic for Need entities.
 *
 * <p>v1.1 — validation for priority/date, filter/sort composition.</p>
 *
 * @author Aarush Shetty Updated by Alan Wheeler
 * @version 1.1
 */
@Service
public class NeedService {

    private static final String SORT_PRIORITY = "priorityDesc";
    private static final String SORT_NEEDED_BY = "neededByAsc";

    private final NeedFileDAO dao;

    public NeedService(NeedFileDAO dao) {
        this.dao = dao;
    }

    /* ---------------- Legacy-compatible API used by older tests/controllers ---------------- */

    public Need getNeed(String id) {
        if (id == null) return null;
        try {
            for (Need n : dao.findAll()) {
                if (id.equals(n.getId()) || id.equals(n.getName())) return n;
            }
            return null;
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    public List<Need> listAll() {
        try {
            return dao.findAll();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    public List<Need> searchNeeds(String term) {
        try {
            return dao.filterAndSort(term, null, null);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    public Need createNeed(Need body) {
        return create(body);
    }

    public Need updateNeed(String id, Need body) {
        return update(id, body);
    }

    public boolean deleteNeed(String id) {
        try {
            List<Need> all = dao.findAll();
            boolean removed = all.removeIf(n -> id.equals(n.getId()) || id.equals(n.getName()));
            if (removed) dao.saveAll(all);
            return removed;
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    /** Find all needs with filter/sort controls. */
    public List<Need> list(String search, List<String> categories, String sort) 
    {
        String srt = (sort == null || sort.isBlank()) ? SORT_PRIORITY : sort.trim();
        if (!SORT_PRIORITY.equalsIgnoreCase(srt) && !SORT_NEEDED_BY.equalsIgnoreCase(srt)) 
        {
            srt = SORT_PRIORITY;
        }
        try {
            return dao.filterAndSort(search, categories, srt);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    /** Create a need (basic validation). */
    public Need create(Need body) 
    {
        normalize(body);
        validate(body);
        try {
            List<Need> all = dao.findAll();
            all.add(body);
            dao.saveAll(all);
            return body;
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    /** Update a need by id (simple replace semantics). */
    public Need update(String id, Need body) 
    {
        normalize(body);
        validate(body);
        try {
            List<Need> all = dao.findAll();
            boolean replaced = false;
            for (int i = 0; i < all.size(); i++) 
            {
                if (id.equals(all.get(i).getId())) 
                {
                    all.set(i, body);
                    replaced = true;
                    break;
                }
            }
            if (!replaced) 
            {
                all.add(body); // upsert for simplicity
            }
            dao.saveAll(all);
            return body;
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    private void validate(Need n) {
        if (n.getName() == null || n.getName().isBlank()) {
            throw new IllegalArgumentException("Need name is required");
        }
        if (n.getCost() < 0) {
            throw new IllegalArgumentException("Need cost cannot be negative");
        }
        if (n.getQuantity() < 0) {
            throw new IllegalArgumentException("Need quantity cannot be negative");
        }
    }

    private void normalize(Need n) 
    {
        // Priority default
        n.setPriority(n.getPriority() == null ? Priority.MEDIUM : n.getPriority());

        // Date validation (ISO yyyy-MM-dd) — allow null/blank
        String nb = n.getNeededBy();
        if (nb != null && !nb.isBlank()) 
        {
            try 
            {
                LocalDate.parse(nb.trim());
            }
             catch (DateTimeParseException ex) 
            {
                n.setNeededBy(null);
            }
        }

        // Categories null-safety is handled in Need#setCategories
        if (n.getCategories() == null) 
        {
            n.setCategories(List.of());
        }
    }
}

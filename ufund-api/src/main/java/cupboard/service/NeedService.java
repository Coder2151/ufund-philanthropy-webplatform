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

    /** Find all needs with filter/sort controls. */
    public List<Need> list(String search, List<String> categories, String sort) throws IOException 
    {
        String srt = (sort == null || sort.isBlank()) ? SORT_PRIORITY : sort.trim();
        if (!SORT_PRIORITY.equalsIgnoreCase(srt) && !SORT_NEEDED_BY.equalsIgnoreCase(srt)) 
        {
            srt = SORT_PRIORITY;
        }
        return dao.filterAndSort(search, categories, srt);
    }

    /** Create a need (basic validation). */
    public Need create(Need body) throws IOException 
    {
        normalize(body);
        List<Need> all = dao.findAll();
        all.add(body);
        dao.saveAll(all);
        return body;
    }

    /** Update a need by id (simple replace semantics). */
    public Need update(String id, Need body) throws IOException 
    {
        normalize(body);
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

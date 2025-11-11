package cupboard.controller;

import cupboard.model.Need;
import cupboard.service.NeedService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * REST controller for Need resources.
 *
 * <p>v1.1 — added filter/sort query parameters and support for
 * new fields categories/priority/neededBy.</p>
 *
 * @author Aarush Shetty Updated by Alan Wheeler
 * @version 1.1
 */
@RestController
@RequestMapping(path = "/api/needs", produces = MediaType.APPLICATION_JSON_VALUE)
public class NeedController {

    private final NeedService service;

    public NeedController(NeedService service) 
    {
        this.service = service;
    }

    /**
     * List needs with optional search, category filter, and sort mode.
     *
     * @param search case-insensitive contains on name/type (optional)
     * @param categories CSV list of category names (optional)
     * @param sort "priorityDesc" (default) or "neededByAsc"
     */
    @GetMapping
    public List<Need> list(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "categories", required = false) String categories,
            @RequestParam(value = "sort", required = false) String sort
    ) {
        List<String> cats = (categories == null || categories.isBlank())
                ? null
                : Arrays.stream(categories.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isBlank())
                        .toList();
        return service.list(search, cats, sort);
    }

    /** Create a new Need (expects id assigned client-side or by future generator). */
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Need create(@RequestBody Need body) {
        return service.create(body);
    }

    /** Update or upsert a Need by id. */
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Need update(@PathVariable("id") String id, @RequestBody Need body) {
        return service.update(id, body);
    }

    /** Delete a need by id (modern API) */
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        try {
            boolean removed = service.deleteNeed(id);
            return removed ? ResponseEntity.ok().build() : ResponseEntity.status(404).build();
        } catch (RuntimeException ex) {
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * Get a single Need by id (modern API).
     */
    @GetMapping(path = "/{id}")
    public ResponseEntity<Need> getById(@PathVariable("id") String id) {
        try {
            Need n = service.getNeed(id);
            if (n == null) return ResponseEntity.status(404).build();
            return ResponseEntity.ok(n);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(500).build();
        }
    }

    /* ---------------- Legacy-compatible controller API used by older tests ---------------- */

    @PostMapping(path = "/legacy/create", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Need> create(@RequestParam("user") String user, @RequestBody Need body) {
        if (!"admin".equals(user)) return ResponseEntity.status(403).build();
        try {
            Need n = service.createNeed(body);
            return ResponseEntity.ok(n);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping(path = "/legacy/{id}")
    public ResponseEntity<Need> get(@PathVariable("id") String id) {
        try {
            Need n = service.getNeed(id);
            if (n == null) return ResponseEntity.status(404).build();
            return ResponseEntity.ok(n);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping(path = "/legacy/listAll")
    public ResponseEntity<List<Need>> listAll() {
        try {
            return ResponseEntity.ok(service.listAll());
        } catch (RuntimeException ex) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping(path = "/legacy/search")
    public ResponseEntity<List<Need>> search(@RequestParam("q") String q) {
        try {
            return ResponseEntity.ok(service.searchNeeds(q));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(500).build();
        }
    }

    @PutMapping(path = "/legacy/{id}")
    public ResponseEntity<Need> update(@RequestParam("user") String user, @PathVariable("id") String id, @RequestBody Need body) {
        if (!"admin".equals(user)) return ResponseEntity.status(403).build();
        try {
            Need updated = service.updateNeed(id, body);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(500).build();
        }
    }

    @DeleteMapping(path = "/legacy/{id}")
    public ResponseEntity<Void> delete(@RequestParam("user") String user, @PathVariable("id") String id) {
        if (!"admin".equals(user)) return ResponseEntity.status(403).build();
        try {
            boolean removed = service.deleteNeed(id);
            return removed ? ResponseEntity.ok().build() : ResponseEntity.status(404).build();
        } catch (RuntimeException ex) {
            return ResponseEntity.status(500).build();
        }
    }
}

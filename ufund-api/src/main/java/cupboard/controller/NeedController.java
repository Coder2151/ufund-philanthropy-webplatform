package cupboard.controller;

import cupboard.model.Need;
import cupboard.service.NeedService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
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
    ) throws IOException 
    {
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
    public Need create(@RequestBody Need body) throws IOException 
    {
        return service.create(body);
    }

    /** Update or upsert a Need by id. */
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Need update(@PathVariable("id") String id, @RequestBody Need body) throws IOException 
    {
        return service.update(id, body);
    }
}

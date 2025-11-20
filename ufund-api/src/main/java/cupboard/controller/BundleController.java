package cupboard.controller;

import cupboard.model.Bundle;
import cupboard.service.BundleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * REST controller for Bundles.
 *
 * <p>CRUD: list, get, upsert (create/update), delete</p>
 *
 * @author RG Stracks
 * @version 1.0
 */
@RestController
@RequestMapping(path = "/api/bundles", produces = MediaType.APPLICATION_JSON_VALUE)

public class BundleController 
{

    private final BundleService service;

    public BundleController(BundleService service)
    {
        this.service = service;
    }

    /**
     * Verifies that the request comes from a manager (username 'admin').
     * @param user the username from the X-User header
     * @throws IllegalArgumentException if user is not a manager
     */
    private void requireManager(String user) {
        if (user == null || !user.equalsIgnoreCase("admin")) {
            throw new IllegalArgumentException("Only managers can perform this action");
        }
    }

    @GetMapping
    public List<Bundle> list() throws IOException 
    {
        return service.list();
    }

    @GetMapping("/{id}")
    public Bundle get(@PathVariable String id) throws IOException 
    {
        return service.get(id).orElseThrow(() -> new IllegalArgumentException("Bundle not found: " + id));
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Bundle create(@RequestHeader(name = "X-User", required = false) String user, 
                        @RequestBody Bundle body) throws IOException 
    {
        requireManager(user);
        return service.upsert(body);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Bundle update(@RequestHeader(name = "X-User", required = false) String user,
                        @PathVariable String id, @RequestBody Bundle body) throws IOException 
    {
        requireManager(user);
        body.setId(id);
        return service.upsert(body);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@RequestHeader(name = "X-User", required = false) String user,
                      @PathVariable String id) throws IOException 
    {
        requireManager(user);
        if (!service.delete(id)) 
        {
            throw new IllegalArgumentException("Bundle not found: " + id);
        }
    }
}

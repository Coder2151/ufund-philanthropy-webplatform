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
    public Bundle create(@RequestBody Bundle body) throws IOException 
    {
        
        return service.upsert(body);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Bundle update(@PathVariable String id, @RequestBody Bundle body) throws IOException 
    {
        body.setId(id);
        return service.upsert(body);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) throws IOException 
    {
        if (!service.delete(id)) 
        {
            throw new IllegalArgumentException("Bundle not found: " + id);
        }
    }
}

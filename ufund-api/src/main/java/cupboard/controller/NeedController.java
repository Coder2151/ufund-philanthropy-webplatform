package cupboard.controller;

import cupboard.model.Need;
import cupboard.service.NeedService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing community needs in the UFund cupboard system.
 * 
 * This controller provides a complete RESTful API for CRUD operations
 * on Need entities, including creation, retrieval, updating, searching,
 * and deletion of community need items.
 * 
 * All endpoints are prefixed with "/api/needs" and return appropriate
 * HTTP status codes and response entities for client consumption.
 * 
 * @author Aarush Shetty
 * @version 1.0
 */


@RestController
@RequestMapping("/api/needs")
public class NeedController {

    /**
     * Creates a new community need in the cupboard.
     * 
     * @param need the Need object to create, provided in the request body
     * @return ResponseEntity containing the created Need with HTTP 200 status
     */

    private final NeedService service;

    /**
     * Constructor-based injection: easier to test and preferred for required dependencies.
     */
    public NeedController(NeedService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Need> create(@RequestHeader(value = "X-User", required = false) String user,
                                       @RequestBody Need need) {
        if (user == null || !"admin".equalsIgnoreCase(user)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.createNeed(need));
    }

    /**
     * Retrieves a specific need by its unique name.
     * 
     * @param name the unique identifier of the need to retrieve
     * @return ResponseEntity with the found Need (HTTP 200) or 
     *         HTTP 404 if no need with the given name exists
     */

    @GetMapping("/{name}")
    public ResponseEntity<Need> get(@PathVariable String name) {
        Need need = service.getNeed(name);
        return need != null ? ResponseEntity.ok(need) : ResponseEntity.notFound().build();
    }

    /**
     * Searches for needs matching a partial name.
     * 
     * @param q the partial name query string to search for
     * @return ResponseEntity containing a list of matching Needs with HTTP 200 status
     */

    @GetMapping("/search")
    public ResponseEntity<List<Need>> search(@RequestParam String q) {
        return ResponseEntity.ok(service.searchNeeds(q));
    }

    /**
     * Lists all needs currently in the cupboard.
     * 
     * @return ResponseEntity containing a list of all Needs with HTTP 200 status
     */

    @GetMapping
    public ResponseEntity<List<Need>> listAll() {
        return ResponseEntity.ok(service.listAll());
    }

    /**
     * Updates an existing need identified by its name.
     * 
     * @param name the unique identifier of the need to update
     * @param updated the Need object with updated properties, provided in the request body
     * @return ResponseEntity containing the updated Need with HTTP 200 status
     */

    @PutMapping("/{name}")
    public ResponseEntity<Need> update(@RequestHeader(value = "X-User", required = false) String user,
                                       @PathVariable String name, @RequestBody Need updated) {
        if (user == null || !"admin".equalsIgnoreCase(user)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.updateNeed(name, updated));
    }

    /**
     * Deletes a need from the cupboard by its unique name.
     * 
     * @param name the unique identifier of the need to delete
     * @return ResponseEntity with HTTP 200 if deletion was successful,
     *         or HTTP 404 if no need with the given name exists
     */

    @DeleteMapping("/{name}")
    public ResponseEntity<Void> delete(@RequestHeader(value = "X-User", required = false) String user,
                                       @PathVariable String name) {
        if (user == null || !"admin".equalsIgnoreCase(user)) {
            return ResponseEntity.status(403).build();
        }
        return service.deleteNeed(name) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
package cupboard.controller;

import cupboard.model.Basket;
import cupboard.model.BasketItem;
import cupboard.service.BasketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for a simple basket supporting Need|Bundle items.
 *
 * @author Aarush Shetty
 * @version 1.0
 */
@RestController
@RequestMapping(path = "/api/basket", produces = MediaType.APPLICATION_JSON_VALUE)
public class BasketController {

    private final BasketService service;
    private static final Logger log = LoggerFactory.getLogger(BasketController.class);

    public BasketController(BasketService service) {
        this.service = service;
    }

    @GetMapping
    public Basket view() {
        // Return enriched basket so frontend sees all item details (name, price, etc.)
        return service.viewEnriched();
    }

    /* ---------------- Legacy-compatible controller API used by older tests ---------------- */

    @GetMapping(path = "/legacy/{user}")
    public ResponseEntity<Basket> get(@PathVariable("user") String user) {
        if ("admin".equals(user)) return ResponseEntity.status(403).build();
        Basket b = service.get(user);
        return ResponseEntity.ok(b);
    }

    @PostMapping(path = "/legacy/add")
    public ResponseEntity<Basket> add(@RequestParam("user") String user, @RequestParam("id") String id, @RequestParam("qty") Integer qty) {
        if ("admin".equals(user)) return ResponseEntity.status(403).build();
        Basket b = service.add(user, id, qty);
        return ResponseEntity.ok(b);
    }

    @PostMapping(path = "/legacy/remove")
    public ResponseEntity<Basket> remove(@RequestParam("user") String user, @RequestParam("id") String id, @RequestParam(value = "qty", required = false) Integer qty) {
        if ("admin".equals(user)) return ResponseEntity.status(403).build();
        Basket b = service.remove(user, id, qty);
        return ResponseEntity.ok(b);
    }

    @PostMapping(path = "/legacy/checkout")
    public ResponseEntity<?> checkout(@RequestParam("user") String user) {
        if ("admin".equals(user)) return ResponseEntity.status(403).build();
        try {
            Basket b = service.checkout(user);
            return ResponseEntity.ok(b);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addItem(@RequestBody BasketItem item) {
        log.info("Received add-to-basket request: kind={}, id={}", item.getKind(), item.getId());
        service.addItem(item);
        // return enriched basket so UI sees full item details (name, price, etc.)
        return ResponseEntity.status(HttpStatus.CREATED).body(service.viewEnriched());
    }

    @DeleteMapping("/{index}")
    public ResponseEntity<?> removeItem(@PathVariable int index) {
        service.removeItem(index);
        // return enriched basket so UI sees full item details
        return ResponseEntity.ok(service.viewEnriched());
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout() {
        try {
            service.checkout("demo");
            return ResponseEntity.ok(Map.of("success", true));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/clear")
    public ResponseEntity<?> clear() {
        service.clear();
        // return enriched basket (will be empty after clear)
        return ResponseEntity.ok(service.viewEnriched());
    }
}


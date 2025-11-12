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
    private static final String DEFAULT_USER = "demo";

    public BasketController(BasketService service) {
        this.service = service;
    }

    /**
     * Gets the current user from the X-User header.
     * Returns the header value if present and non-empty, otherwise returns DEFAULT_USER.
     */
    private String getCurrentUser(@RequestHeader(value = "X-User", required = false) String user) {
        if (user != null && !user.trim().isEmpty()) {
            return user.trim();
        }
        return DEFAULT_USER;
    }

    @GetMapping
    public Basket view(@RequestHeader(value = "X-User", required = false) String user) {
        // Return enriched basket so frontend sees all item details (name, price, etc.)
        String currentUser = getCurrentUser(user);
        log.info("GET /api/basket for user: {}", currentUser);
        return service.viewEnriched(currentUser);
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
    public ResponseEntity<?> legacyCheckout(@RequestParam("user") String user) {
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
    public ResponseEntity<?> addItem(@RequestBody BasketItem item, @RequestHeader(value = "X-User", required = false) String user) {
        String currentUser = getCurrentUser(user);
        log.info("Received add-to-basket request from {}: kind={}, id={}, qty={}", currentUser, item.getKind(), item.getId(), item.getQuantity());
        
        // Validate quantity
        if (item.getQuantity() <= 0) {
            log.warn("Invalid quantity: {}", item.getQuantity());
            return ResponseEntity.badRequest().body(Map.of("error", "Quantity must be greater than 0"));
        }
        
        service.addItemForUser(item, currentUser);
        // return enriched basket so UI sees full item details (name, price, etc.)
        return ResponseEntity.status(HttpStatus.CREATED).body(service.viewEnriched(currentUser));
    }

    @DeleteMapping("/{index}")
    public ResponseEntity<?> removeItem(@PathVariable int index, @RequestHeader(value = "X-User", required = false) String user) {
        String currentUser = getCurrentUser(user);
        log.info("Removing item {} for user {}", index, currentUser);
        service.removeItemForUser(index, currentUser);
        // return enriched basket so UI sees full item details
        return ResponseEntity.ok(service.viewEnriched(currentUser));
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestHeader(value = "X-User", required = false) String user) {
        String currentUser = getCurrentUser(user);
        try {
            // Get the enriched basket BEFORE checkout (shows items being purchased)
            Basket checkoutBasket = service.viewEnriched(currentUser);
            log.info("Checkout for {}: basket has {} items", currentUser, checkoutBasket.getItems().size());
            
            // Log each item for debugging
            for (BasketItem item : checkoutBasket.getItems()) {
                log.info("Checkout item: kind={}, id={}, qty={}, price={}", item.getKind(), item.getId(), item.getQuantity(), item.getPrice());
            }
            
            // Calculate total (sum of price * quantity for each item)
            double total = checkoutBasket.getItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
            
            // Calculate total quantity (sum of all quantities, not count of unique items)
            int totalQuantity = checkoutBasket.getItems().stream()
                .mapToInt(BasketItem::getQuantity)
                .sum();
            
            log.info("Checkout calculated: total={}, totalQuantity={}", total, totalQuantity);
            
            // Perform checkout (this clears the basket)
            service.checkout(currentUser);
            
            // Return checkout summary with the calculated values
            return ResponseEntity.ok(Map.of(
                "success", true,
                "items", checkoutBasket.getItems(),
                "total", total,
                "totalQuantity", totalQuantity
            ));
        } catch (IllegalStateException ex) {
            log.error("Checkout failed for {}: {}", currentUser, ex.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/clear")
    public ResponseEntity<?> clear(@RequestHeader(value = "X-User", required = false) String user) {
        String currentUser = getCurrentUser(user);
        service.clearForUser(currentUser);
        // return enriched basket (will be empty after clear)
        return ResponseEntity.ok(service.viewEnriched(currentUser));
    }
}


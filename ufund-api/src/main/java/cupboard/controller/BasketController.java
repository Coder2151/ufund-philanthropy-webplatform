package cupboard.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cupboard.model.Basket;
import cupboard.service.BasketService;

/**
 * REST controller for the helper funding basket workflow.
 *
 * <p>The acting user is provided via the <code>X-User</code> request header.
 * All endpoints operate on that user's basket.</p>
 *
 * <p>Endpoints:
 * <ul>
 *   <li><b>GET</b> <code>/api/basket</code> — fetch current basket</li>
 *   <li><b>POST</b> <code>/api/basket/{name}?qty=1</code> — add to basket</li>
 *   <li><b>DELETE</b> <code>/api/basket/{name}?qty=1</code> — remove some or all</li>
 *   <li><b>POST</b> <code>/api/basket/checkout</code> — fund and clear basket</li>
 * </ul>
 * </p>
 *
 * @author Alan Wheeler
 * @version 1.0
 */
@RestController
@RequestMapping("/api/basket")
public class BasketController {

    private final BasketService service;

    /**
     * Constructor-based injection of required service.
     *
     * @param service basket service
     */
    public BasketController(BasketService service) {
        this.service = service;
    }

    /**
     * Returns the current user's basket.
     *
     * @param user username from header
     * @return the basket
     */
    @GetMapping
    public ResponseEntity<Basket> get(@RequestHeader("X-User") String user) {
        if (user != null && "admin".equalsIgnoreCase(user.trim())) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.get(user));
    }

    /**
     * Adds quantity of a need to the basket.
     *
     * @param user username from header
     * @param name need name
     * @param qty  optional quantity (defaults to 1)
     * @return updated basket
     */
    @PostMapping("/{name}")
    public ResponseEntity<Basket> add(@RequestHeader("X-User") String user,
                                      @PathVariable String name,
                                      @RequestParam(name = "qty", required = false) Integer qty) {
        if (user != null && "admin".equalsIgnoreCase(user.trim())) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.add(user, name, qty));
    }

    /**
     * Removes quantity of a need (or the entire line) from the basket.
     *
     * @param user username from header
     * @param name need name
     * @param qty  optional quantity; if null, removes the whole line
     * @return updated basket
     */
    @DeleteMapping("/{name}")
    public ResponseEntity<Basket> remove(@RequestHeader("X-User") String user,
                                         @PathVariable String name,
                                         @RequestParam(name = "qty", required = false) Integer qty) {
        if (user != null && "admin".equalsIgnoreCase(user.trim())) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.remove(user, name, qty));
    }

    /**
     * Performs checkout: deducts selected items from cupboard stock and clears the basket.
     *
     * @param user username from header
     * @return the (now empty) basket
     */
    @PostMapping("/checkout")
    public ResponseEntity<Basket> checkout(@RequestHeader("X-User") String user) {
        if (user != null && "admin".equalsIgnoreCase(user.trim())) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.checkout(user));
    }
}

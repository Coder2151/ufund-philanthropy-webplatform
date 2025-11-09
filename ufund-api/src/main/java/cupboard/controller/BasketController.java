package cupboard.controller;

import cupboard.model.Basket;
import cupboard.model.BasketItem;
import cupboard.service.BasketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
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

    public BasketController(BasketService service) {
        this.service = service;
    }

    @GetMapping
    public Basket view() {
        return service.view();
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public void addItem(@RequestBody BasketItem item) {
        service.addItem(item);
    }

    @DeleteMapping("/{index}")
    public void removeItem(@PathVariable int index) {
        service.removeItem(index);
    }

    @PostMapping("/checkout")
    public Map<String,Object> checkout() throws IOException {
        return service.checkoutSummary();
    }

    @PostMapping("/clear")
    public void clear() { service.clear(); }
}

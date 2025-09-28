package cupboard.controller;

import cupboard.model.Need;
import cupboard.service.NeedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/needs")
public class NeedController {

    @Autowired
    private NeedService service;

    @PostMapping
    public ResponseEntity<Need> create(@RequestBody Need need) {
        return ResponseEntity.ok(service.createNeed(need));
    }

    @GetMapping("/{name}")
    public ResponseEntity<Need> get(@PathVariable String name) {
        Need need = service.getNeed(name);
        return need != null ? ResponseEntity.ok(need) : ResponseEntity.notFound().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<Need>> search(@RequestParam String q) {
        return ResponseEntity.ok(service.searchNeeds(q));
    }

    @GetMapping
    public ResponseEntity<List<Need>> listAll() {
        return ResponseEntity.ok(service.listAll());
    }

    @PutMapping("/{name}")
    public ResponseEntity<Need> update(@PathVariable String name, @RequestBody Need updated) {
        return ResponseEntity.ok(service.updateNeed(name, updated));
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<Void> delete(@PathVariable String name) {
        return service.deleteNeed(name) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
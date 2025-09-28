package cupboard.service;

// Update the import to match the actual location of the Need class
import cupboard.model.Need;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class NeedService {
    private final Map<String, Need> cupboard = new ConcurrentHashMap<>();

    public Need createNeed(Need need) {
        cupboard.put(need.getName(), need);
        return need;
    }

    public Need getNeed(String name) {
        return cupboard.get(name);
    }

    public List<Need> searchNeeds(String partialName) {
        return cupboard.values().stream()
            .filter(n -> n.getName().toLowerCase().contains(partialName.toLowerCase()))
            .collect(Collectors.toList());
    }

    public List<Need> listAll() {
        return new ArrayList<>(cupboard.values());
    }

    public Need updateNeed(String name, Need updated) {
        cupboard.put(name, updated);
        return updated;
    }

    public boolean deleteNeed(String name) {
        return cupboard.remove(name) != null;
    }
}
package cupboard.service;

import cupboard.model.*;
import cupboard.persistence.BundleFileDAO;
import cupboard.persistence.NeedFileDAO;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

/**
 * BasketService — holds items in memory and computes totals.
 *
 * <p>This is intentionally simple: one global basket for the app instance.
 * Swap to a per-user map if/when you add sessions.</p>
 *
 * @author Aarush Shetty
 * @version 1.0
 */
@Service
public class BasketService {

    private final Basket basket = new Basket();
    private final NeedFileDAO needDao;
    private final BundleFileDAO bundleDao;

    public BasketService(NeedFileDAO needDao, BundleFileDAO bundleDao) {
        this.needDao = needDao;
        this.bundleDao = bundleDao;
    }

    public Basket view() { return basket; }

    public void addItem(BasketItem item) {
        if (!"need".equalsIgnoreCase(item.getKind()) && !"bundle".equalsIgnoreCase(item.getKind())) {
            throw new IllegalArgumentException("kind must be 'need' or 'bundle'");
        }
        basket.getItems().add(new BasketItem(item.getKind().toLowerCase(Locale.ROOT), item.getId()));
    }

    public void removeItem(int index) {
        if (index < 0 || index >= basket.getItems().size()) return;
        basket.getItems().remove(index);
    }

    public Map<String, Object> checkoutSummary() throws IOException {
        int total = 0;
        List<Map<String, Object>> lines = new ArrayList<>();

        Map<String, Integer> needPrices = new HashMap<>();
        needDao.findAll().forEach(n -> needPrices.put(n.getId(), Math.max(0, n.getPrice())));

        Map<String, Integer> bundlePrices = new HashMap<>();
        bundleDao.findAll().forEach(b -> bundlePrices.put(b.getId(), Math.max(0, b.getPrice())));

        for (BasketItem it : basket.getItems()) {
            if ("need".equals(it.getKind())) {
                int price = needPrices.getOrDefault(it.getId(), 0);
                total += price;
                lines.add(Map.of("kind","need","id",it.getId(),"price",price));
            } else {
                int price = bundlePrices.getOrDefault(it.getId(), 0);
                total += price;
                lines.add(Map.of("kind","bundle","id",it.getId(),"price",price));
            }
        }
        return Map.of("total", total, "items", lines);
    }

    public void clear() {
        basket.clear();
    }
}

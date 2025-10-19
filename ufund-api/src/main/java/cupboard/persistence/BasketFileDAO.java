package cupboard.persistence;

import java.io.File;
import java.io.IOException;
import java.util.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import cupboard.model.Basket;

/**
 * File-backed DAO for persisting user baskets as JSON.
 *
 * <p>Baskets are serialized as a list and materialized into a map keyed by
 * username when loaded.</p>
 *
 * <p>Configure the file path with <code>files.baskets</code> in
 * <code>application.properties</code>. Defaults to <code>data/baskets.json</code>.</p>
 *
 * @author RG Stracks
 * @version 1.0
 */
@Component
public class BasketFileDAO 
{

    private final ObjectMapper mapper;
    private final File file;

    /**
     * Creates a new DAO.
     *
     * @param mapper Jackson object mapper
     * @param path   JSON file path (config key: files.baskets)
     */
    public BasketFileDAO(ObjectMapper mapper,@Value("${files.baskets:data/baskets.json}") String path) 
    {
        this.mapper = mapper;
        this.file = new File(path);
    }

    /**
     * Loads all baskets from disk.
     *
     * @return map of username → basket; empty if file missing
     * @throws IOException if reading fails
     */
    public synchronized Map<String, Basket> loadAll() throws IOException 
    {
        if (!file.exists()) 
        {
            return new HashMap<>();
        }

        List<Basket> list = mapper.readValue(file, new TypeReference<List<Basket>>() {});
        Map<String, Basket> map = new HashMap<>();

        for (Basket b : list) 
        {
            map.put(b.getUsername(), b);
        }

        return map;
    }

    /**
     * Writes all baskets to disk as a list of values.
     *
     * @param baskets map of username → basket
     * @throws IOException if writing fails
     */
    public synchronized void saveAll(Map<String, Basket> baskets) throws IOException 
    {
        File parent = file.getParentFile();

        if (parent != null && !parent.exists()) 
        {
            parent.mkdirs();
        }
        mapper.writeValue(file, new ArrayList<>(baskets.values()));
    }
}

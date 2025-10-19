package cupboard.persistence;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import cupboard.model.Need;

/**
 * File-backed DAO for persisting {@link Need} data as JSON.
 *
 * <p>This class reads all needs from a JSON file on startup and writes
 * the entire list on each mutation. It keeps the persistence concerns
 * separate from the service layer.</p>
 *
 * <p>Configure the file path with <code>files.needs</code> in
 * <code>application.properties</code>. Defaults to <code>data/needs.json</code>.</p>
 *
 * @author RG Stracks
 * @version 1.0
 */
@Component
public class NeedFileDAO 
{

    private final ObjectMapper mapper;
    private final File file;

    /**
     * Creates a new DAO.
     *
     * @param mapper Jackson object mapper
     * @param path   JSON file path (config key: files.needs)
     */
    public NeedFileDAO(ObjectMapper mapper,@Value("${files.needs:data/needs.json}") String path) 
    {
        this.mapper = mapper;
        this.file = new File(path);
    }

    /**
     * Loads all needs from disk.
     *
     * @return list of needs; empty if file missing
     * @throws IOException if reading fails
     */
    public synchronized List<Need> loadAll() throws IOException 
    {
        if (!file.exists()) 
        {
            return new ArrayList<>();
        }
        return mapper.readValue(file, new TypeReference<List<Need>>() {});
    }

    /**
     * Writes the given list of needs to disk, creating directories as needed.
     *
     * @param needs list of needs to save
     * @throws IOException if writing fails
     */
    public synchronized void saveAll(List<Need> needs) throws IOException 
    {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) 
        {
            parent.mkdirs();
        }
        mapper.writeValue(file, needs);
    }
}
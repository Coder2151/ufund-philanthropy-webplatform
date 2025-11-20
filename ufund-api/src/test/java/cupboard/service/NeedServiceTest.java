package cupboard.service;

import cupboard.model.Need;
import cupboard.model.Priority;
import cupboard.persistence.NeedFileDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("Service-tier")
class NeedServiceTest {

    private NeedFileDAO dao;
    private NeedService service;

    @BeforeEach
    void setUp() {
        dao = Mockito.mock(NeedFileDAO.class);
        service = new NeedService(dao);
    }

    @Test
    void createAndGet_happyPath() throws IOException {
        // Setup
        Need need = new Need("blanket", 12.5, 2, "Clothing");
        when(dao.findAll()).thenReturn(new java.util.ArrayList<>(List.of(need)));

        // Invoke
        service.createNeed(need); // This calls create which calls saveAll

        // Analyze
        Need fetched = service.getNeed("blanket");
        assertNotNull(fetched);
        assertEquals("blanket", fetched.getName());
    }

    @Test
    void search_caseInsensitiveMatches() throws IOException {
        // Setup
        Need n1 = new Need("Blanket", 12.5, 2, "Clothing");
        when(dao.filterAndSort("blank", null, null)).thenReturn(List.of(n1));

        // Invoke
        List<Need> results = service.searchNeeds("blank");

        // Analyze
        assertEquals(1, results.size());
        assertEquals("Blanket", results.get(0).getName());
    }

    @Test
    void updateAndDelete() throws IOException {
        // Setup
        Need n = new Need("blanket", 12.5, 2, "Clothing");
        when(dao.findAll()).thenReturn(new java.util.ArrayList<>(List.of(n)));

        // Invoke update
        Need updated = new Need("blanket", 9.99, 5, "Clothing");
        service.updateNeed("blanket", updated);

        // Verify saveAll called
        verify(dao, atLeastOnce()).saveAll(anyList());

        // Invoke delete
        when(dao.findAll()).thenReturn(new java.util.ArrayList<>(List.of(n)));
        boolean deleted = service.deleteNeed("blanket");

        // Analyze delete
        assertTrue(deleted);
        verify(dao, atLeastOnce()).saveAll(anyList());
    }

    @Test
    void list_withParams() throws IOException {
        // Setup
        List<String> cats = List.of("Food");
        String sort = "priorityDesc";
        when(dao.filterAndSort("water", cats, sort)).thenReturn(List.of(new Need("Water", 1.0, 1, "Food")));

        // Invoke
        List<Need> result = service.list("water", cats, sort);

        // Assert
        assertEquals(1, result.size());
        verify(dao).filterAndSort("water", cats, sort);
    }

    @Test
    void list_defaultSort() throws IOException {
        // Invoke
        service.list(null, null, null);

        // Assert
        verify(dao).filterAndSort(null, null, "priorityDesc");
    }

    @Test
    void create_validatesInput() {
        Need n = new Need("", -1.0, -1, "");
        assertThrows(IllegalArgumentException.class, () -> service.create(n));
    }

    @Test
    void daoExceptions_areWrappedInRuntimeException() throws IOException {
        // Setup
        when(dao.findAll()).thenThrow(new IOException("DB Error"));
        when(dao.filterAndSort(any(), any(), any())).thenThrow(new IOException("DB Error"));
        
        // Execute & Assert
        assertThrows(RuntimeException.class, () -> service.listAll());
        assertThrows(RuntimeException.class, () -> service.getNeed("id"));
        assertThrows(RuntimeException.class, () -> service.searchNeeds("term"));
        assertThrows(RuntimeException.class, () -> service.deleteNeed("id"));
        assertThrows(RuntimeException.class, () -> service.list(null, null, null));
        
        Need n = new Need("n", 1, 1, "t");
        assertThrows(RuntimeException.class, () -> service.create(n));
        assertThrows(RuntimeException.class, () -> service.update("id", n));
    }

    @Test
    void list_invalidSort_defaultsToPriority() throws IOException {
        service.list(null, null, "invalid");
        verify(dao).filterAndSort(null, null, "priorityDesc");
    }

    @Test
    void create_normalizesData_checkReturn() {
        Need n = new Need("n", 1, 1, "c");
        n.setPriority(null);
        n.setNeededBy("invalid-date");
        
        Need created = service.create(n);
        
        assertEquals(Priority.MEDIUM, created.getPriority());
        assertNull(created.getNeededBy());
    }

    @Test
    void create_validatesFields() {
        Need n1 = new Need(null, 1, 1, "c");
        assertThrows(IllegalArgumentException.class, () -> service.create(n1));
        
        Need n2 = new Need("name", 1.0, 1, "c");
        org.springframework.test.util.ReflectionTestUtils.setField(n2, "price", -1.0);
        assertThrows(IllegalArgumentException.class, () -> service.create(n2));
        
        Need n3 = new Need("name", 1.0, 1, "c");
        org.springframework.test.util.ReflectionTestUtils.setField(n3, "quantity", -1);
        assertThrows(IllegalArgumentException.class, () -> service.create(n3));
    }
}

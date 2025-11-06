package cupboard.controller;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@Tag("Controller-tier")
class AuthControllerTest {

    private final AuthController controller = new AuthController();

    @Test
    void login_admin_returnsManagerRole() {
        Map<String, String> body = Map.of("username", "admin");
        ResponseEntity<Map<String, String>> resp = controller.login(body);
        assertEquals(200, resp.getStatusCode().value());
        assertNotNull(resp.getBody());
        assertEquals("admin", resp.getBody().get("username"));
        assertEquals("manager", resp.getBody().get("role"));
    }

    @Test
    void login_other_returnsHelperRole() {
        Map<String, String> body = Map.of("username", "bob");
        ResponseEntity<Map<String, String>> resp = controller.login(body);
        assertEquals(200, resp.getStatusCode().value());
        assertEquals("bob", resp.getBody().get("username"));
        assertEquals("helper", resp.getBody().get("role"));
    }

    @Test
    void me_withHeader_returnsIdentity() {
        ResponseEntity<Map<String, String>> resp = controller.me("admin");
        assertEquals(200, resp.getStatusCode().value());
        assertEquals("admin", resp.getBody().get("username"));
        assertEquals("manager", resp.getBody().get("role"));
    }

    @Test
    void me_noHeader_returnsEmptyHelper() {
        ResponseEntity<Map<String, String>> resp = controller.me(null);
        assertEquals(200, resp.getStatusCode().value());
        assertEquals("", resp.getBody().get("username"));
        // empty username is not admin, so role should be helper per controller logic
        assertEquals("helper", resp.getBody().get("role"));
    }

    @Test
    void logout_returnsOkNoContent() {
        ResponseEntity<Void> resp = controller.logout();
        assertEquals(200, resp.getStatusCode().value());
        assertNull(resp.getBody());
    }
}

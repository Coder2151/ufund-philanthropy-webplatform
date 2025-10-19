package cupboard.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller providing a minimal authentication API for the UFund system.
 * <p>This controller supports a simple login mechanism:
 * <ul>
 *   <li>The user sends a username to <code>/api/auth/login</code>.</li>
 *   <li>If the username is <b>admin</b>, the role is <b>manager</b>.</li>
 *   <li>Any other username is treated as a <b>helper</b>.</li>
 * </ul>
 *
 * <p>No sessions or credentials are persisted; this only supports the course MVP.
 * Clients may also send a <code>X-User</code> header with requests so other
 * controllers know the acting username and role.</p>
 *
 * @author Alan Wheeler
 * @version 1.0
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /**
     * Logs in a user by mapping a username to a role.
     *
     * @param body JSON body containing <code>username</code>
     * @return a small JSON with <code>username</code> and <code>role</code>
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "").trim();
        String role = "admin".equalsIgnoreCase(username) ? "manager" : "helper";
        return ResponseEntity.ok(Map.of("username", username, "role", role));
    }

    /**
     * Logs out the user. No server state is kept for this MVP.
     *
     * @return HTTP 200 with no content
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.ok().build();
    }

    /**
     * Returns the current identity inferred from the <code>X-User</code> header.
     *
     * @param xUser optional header with the current username
     * @return JSON containing <code>username</code> and derived <code>role</code>
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, String>> me(
            @RequestHeader(value = "X-User", required = false) String xUser) {
        String username = xUser == null ? "" : xUser.trim();
        String role = "admin".equalsIgnoreCase(username) ? "manager" : "helper";
        return ResponseEntity.ok(Map.of("username", username, "role", role));
    }
}

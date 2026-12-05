package edu.iiitb.erp.specialisation;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/session")
public class SessionController {
    @GetMapping
    public Map<String, Object> session(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof OidcUser user)) return Map.of("authenticated", false);
        boolean admin = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return Map.of("authenticated", true, "name", user.getFullName(), "email", user.getEmail(), "role", admin ? "ADMIN" : "USER");
    }
}

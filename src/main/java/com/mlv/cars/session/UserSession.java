package com.mlv.cars.session;

import com.mlv.cars.model.UserRole;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

import java.io.Serializable;

/**
 * Session-scoped bean: retains user-specific data across multiple requests
 * during the same HTTP session (login state, username, role, etc.)
 */
@Component
@Scope(value = WebApplicationContext.SCOPE_SESSION, proxyMode = ScopedProxyMode.TARGET_CLASS)
@Getter
@Setter
public class UserSession implements Serializable {

    private Long userId;
    private String username;
    private UserRole role;
    private boolean authenticated = false;

    public boolean isAdmin() {
        return UserRole.ADMIN.equals(role);
    }

    public void login(Long userId, String username, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.authenticated = true;
    }

    public void logout() {
        this.userId = null;
        this.username = null;
        this.role = null;
        this.authenticated = false;
    }
}

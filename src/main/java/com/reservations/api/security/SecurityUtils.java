package com.reservations.api.security;

import com.reservations.api.model.RoleName;
import com.reservations.api.model.User;
import com.reservations.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));
    }

    public boolean isAdmin() {
        User user = getCurrentUser();
        return user.getRoles().stream().anyMatch(r -> r.getName() == RoleName.ROLE_ADMIN);
    }

    public Long getRestaurantScope() {
        User user = getCurrentUser();
        if (user.getRoles().stream().anyMatch(r -> r.getName() == RoleName.ROLE_ADMIN)) {
            return null;
        }
        if (user.getRestaurant() == null) {
            throw new RuntimeException("Non-admin user must be assigned to a restaurant");
        }
        return user.getRestaurant().getId();
    }
}

package com.example.bookshop.security;

import com.example.bookshop.entity.Role;
import com.example.bookshop.entity.User;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class CustomUserDetailsTest {

    @Test
    void authoritiesAlwaysUseRolePrefixWithoutDuplicatingExistingPrefix() {
        Role adminRole = new Role();
        adminRole.setRoleName("ADMIN");
        Role userRole = new Role();
        userRole.setRoleName("ROLE_USER");

        User user = new User();
        user.setRoles(Set.of(adminRole, userRole));

        Set<String> authorities = new CustomUserDetails(user).getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .collect(Collectors.toSet());

        assertThat(authorities).containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_USER");
    }
}

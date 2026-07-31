package dev.cristiano.estoque.config;

import dev.cristiano.estoque.domain.User;
import dev.cristiano.estoque.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JpaUserDetailsServiceTest {

    @Test
    void loadUserByUsername_ShouldReturnUserDetailsWhenUserExists() {
        UserRepository userRepository = mock(UserRepository.class);
        User user = new User();
        user.setUsername("admin");
        user.setPassword("secret");
        user.setRole("ADMIN");
        user.setEnabled(true);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        JpaUserDetailsService service = new JpaUserDetailsService(userRepository);
        UserDetails details = service.loadUserByUsername("admin");

        assertEquals("admin", details.getUsername());
        assertEquals("secret", details.getPassword());
        assertEquals("ROLE_ADMIN", details.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void loadUserByUsername_ShouldThrowWhenUserDoesNotExist() {
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        JpaUserDetailsService service = new JpaUserDetailsService(userRepository);

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("missing"));
    }
}

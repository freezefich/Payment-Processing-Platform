package kg.devcats.paysystemapi.config.security;

import kg.devcats.paysystemapi.config.security.service.ClientUserDetailsService;
import kg.devcats.paysystemapi.persistence.entity.Client;
import kg.devcats.paysystemapi.persistence.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientUserDetailsServiceTest {

    @Mock
    private ClientRepository repo;

    @InjectMocks
    private ClientUserDetailsService service;

    // если прям хочется "клиента в beforeEach" — можно держать базового
    // и менять поля в тестах, но чаще удобнее фабрика:
    private Client client(String username, String password, boolean blocked) {
        Client c = new Client();
        c.setUsername(username);
        c.setPassword(password);
        c.setBlocked(blocked);
        return c;
    }

    @Test
    void loadUser_unknown_shouldThrow() {
        when(repo.findByUsernameAndRemovedAtIsNull("x")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("x"));
    }

    @Test
    void loadUser_blocked_shouldThrow() {
        Client c = client("c1", "{noop}p", true);
        when(repo.findByUsernameAndRemovedAtIsNull("c1")).thenReturn(Optional.of(c));

        assertThrows(DisabledException.class, () -> service.loadUserByUsername("c1"));
    }

    @Test
    void loadUser_ok_shouldReturnUserDetails() {
        Client c = client("c1", "{noop}p", false);
        when(repo.findByUsernameAndRemovedAtIsNull("c1")).thenReturn(Optional.of(c));

        var ud = service.loadUserByUsername("c1");

        assertEquals("c1", ud.getUsername());
        assertEquals("{noop}p", ud.getPassword());
        assertTrue(
                ud.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CLIENT"))
        );
    }
}
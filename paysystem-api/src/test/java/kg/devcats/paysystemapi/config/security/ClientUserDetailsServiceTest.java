package kg.devcats.paysystemapi.config.security;

import kg.devcats.paysystemapi.config.security.service.ClientUserDetailsService;
import kg.devcats.paysystemapi.persistence.entity.Client;
import kg.devcats.paysystemapi.persistence.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class ClientUserDetailsServiceTest {

    @Test
    void loadUser_unknown_shouldThrow() {
        ClientRepository repo = Mockito.mock(ClientRepository.class);
        when(repo.findByUsernameAndRemovedAtIsNull("x")).thenReturn(Optional.empty());

        ClientUserDetailsService service = new ClientUserDetailsService(repo);

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("x"));
    }

    @Test
    void loadUser_blocked_shouldThrow() {
        ClientRepository repo = Mockito.mock(ClientRepository.class);

        Client c = new Client();
        c.setUsername("c1");
        c.setPassword("{noop}p");
        c.setBlocked(true);

        when(repo.findByUsernameAndRemovedAtIsNull("c1")).thenReturn(Optional.of(c));

        ClientUserDetailsService service = new ClientUserDetailsService(repo);

        assertThrows(DisabledException.class, () -> service.loadUserByUsername("c1"));
    }

    @Test
    void loadUser_ok_shouldReturnUserDetails() {
        ClientRepository repo = Mockito.mock(ClientRepository.class);

        Client c = new Client();
        c.setUsername("c1");
        c.setPassword("{noop}p");
        c.setBlocked(false);

        when(repo.findByUsernameAndRemovedAtIsNull("c1")).thenReturn(Optional.of(c));

        ClientUserDetailsService service = new ClientUserDetailsService(repo);

        var ud = service.loadUserByUsername("c1");
        assertEquals("c1", ud.getUsername());
        assertEquals("{noop}p", ud.getPassword());
        assertTrue(ud.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CLIENT")));
    }
}

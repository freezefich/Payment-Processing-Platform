package kg.devcats.paysystem.paysystemaggregatorapi.config;

import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;

@Service("clientUserDetailsService")
@RequiredArgsConstructor
public class ClientUserDetailsService implements UserDetailsService {

    @Value("${commission.username}")
    private String commissionUsername;

    private final ClientRepository clientRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        var client = clientRepository.findByUsernameAndRemovedAtIsNull(username)
                .orElseThrow(() -> new UsernameNotFoundException("Client not found: " + username));

        if (client.isBlocked()) {
            throw new DisabledException("Client is blocked");
        }
        ClientRole role = commissionUsername.equals(username)
            ? ClientRole.COMMISSION
            : ClientRole.CLIENT;

        return User.withUsername(client.getUsername())
            .password(client.getPassword())
            .roles(role.name())
            .build();
    }
}

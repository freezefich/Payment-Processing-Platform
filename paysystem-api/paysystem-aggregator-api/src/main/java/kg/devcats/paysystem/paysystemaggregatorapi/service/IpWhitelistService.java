package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemaggregatorapi.config.IpWhitelistProperties;
import org.springframework.stereotype.Service;

@Service
public class IpWhitelistService {

    private final IpWhitelistProperties properties;

    public IpWhitelistService(IpWhitelistProperties properties) {
        this.properties = properties;
    }

    public boolean isAllowed(String ip) {
        return properties.getAllowedIps().contains(ip);
    }
}
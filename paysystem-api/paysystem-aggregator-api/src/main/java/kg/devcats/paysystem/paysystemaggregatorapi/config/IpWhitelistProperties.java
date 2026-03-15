package kg.devcats.paysystem.paysystemaggregatorapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "security.ip-whitelist")
public class IpWhitelistProperties {

    private List<String> allowedIps = new ArrayList<>();

    public List<String> getAllowedIps() {
        return allowedIps;
    }

    public void setAllowedIps(List<String> allowedIps) {
        this.allowedIps = allowedIps;
    }
}

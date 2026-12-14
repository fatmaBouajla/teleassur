package tn.teleassur.gateway;

import org.springframework.cloud.gateway.config.HttpClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class DnsConfig {

    // Cache DNS court : les conteneurs Docker redemarres sont retrouves rapidement
    @Bean
    public HttpClientCustomizer cacheDnsCourt() {
        return httpClient -> httpClient.resolver(spec -> spec
                .cacheMaxTimeToLive(Duration.ofSeconds(5))
                .cacheNegativeTimeToLive(Duration.ofSeconds(5)));
    }
}

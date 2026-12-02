package ps.qaryati.geography.client;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class GeocodingConfig {
    @Bean
    RestClient nominatimRestClient(
            @Value("${GEOCODING_BASE_URL:https://nominatim.openstreetmap.org}") String baseUrl,
            @Value("${GEOCODING_USER_AGENT:QaryatiCourseProject/1.0}") String userAgent) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        return RestClient.builder().baseUrl(baseUrl).requestFactory(factory)
                .defaultHeader(HttpHeaders.USER_AGENT, userAgent).build();
    }
}

package vives.be.Eindproject.java.backend.client;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
@EnableConfigurationProperties(RebrickableProperties.class)
public class RebrickableConfig {

	/** The connect and read timeouts come from the spring.http.clients.* properties. */
	@Bean
	RebrickableHttpClient rebrickableHttpClient(RestClient.Builder builder, RebrickableProperties properties) {
		RestClient restClient = builder
				.baseUrl(properties.baseUrl())
				.defaultHeader(HttpHeaders.AUTHORIZATION, "key " + properties.apiKey())
				.build();
		return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
				.build()
				.createClient(RebrickableHttpClient.class);
	}
}

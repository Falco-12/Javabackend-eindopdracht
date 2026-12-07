package vives.be.Eindproject.java.backend.client;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.time.Duration;

import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import vives.be.Eindproject.java.backend.exception.ExternalApiException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeout;

/** Proves that the configured read timeout is applied, using a local server that answers too late. */
@SpringBootTest(properties = {
		"spring.http.clients.read-timeout=300ms",
		"spring.datasource.url=jdbc:h2:mem:timeout" })
class RebrickableTimeoutTest {

	private static final HttpServer SLOW_SERVER = startSlowServer();

	@Autowired
	private RebrickableGateway gateway;

	@DynamicPropertySource
	static void properties(DynamicPropertyRegistry registry) {
		registry.add("rebrickable.base-url", () -> "http://localhost:" + SLOW_SERVER.getAddress().getPort());
	}

	@AfterAll
	static void stopServer() {
		SLOW_SERVER.stop(0);
	}

	@Test
	void slowResponseIsCutOffByTheReadTimeout() {
		assertTimeout(Duration.ofSeconds(3), () -> assertThatThrownBy(() -> gateway.findSet("10295-1"))
				.isInstanceOf(ExternalApiException.class));
	}

	private static HttpServer startSlowServer() {
		try {
			HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
			server.createContext("/", exchange -> {
				try {
					Thread.sleep(5000);
				} catch (InterruptedException exception) {
					Thread.currentThread().interrupt();
				}
				exchange.close();
			});
			server.start();
			return server;
		} catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}
	}
}

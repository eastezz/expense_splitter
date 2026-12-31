package io.github.eastezz.fairshare;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

/**
 * Checks the settings in application-online.properties. The requests look like the ones from the
 * hosting service: plain HTTP, with the original HTTPS address in the X-Forwarded-... headers.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
		properties = { "app.google.client-id=test-client", "app.google.client-secret=test-secret" })
@ActiveProfiles("online")
class OnlineSettingsTest {

	@LocalServerPort
	private int port;

	@Test
	void googleSendsTheBrowserBackToTheHttpsAddress() throws Exception {
		HttpResponse<String> response = getThroughHttps("/oauth2/authorization/google");

		assertThat(response.headers().firstValue("Location").orElse(""))
			.contains("redirect_uri=https://app.example.com/login/oauth2/code/google");
	}

	@Test
	void allCookiesAreSecure() throws Exception {
		HttpResponse<String> response = getThroughHttps("/oauth2/authorization/google");

		assertThat(response.headers().allValues("Set-Cookie"))
			.anyMatch(cookie -> cookie.startsWith("JSESSIONID="))
			.anyMatch(cookie -> cookie.startsWith("XSRF-TOKEN="))
			.allMatch(cookie -> cookie.contains("Secure"));
	}

	@Test
	void swaggerIsSwitchedOff() throws Exception {
		assertThat(getThroughHttps("/v3/api-docs").statusCode()).isEqualTo(404);
		assertThat(getThroughHttps("/swagger-ui/index.html").statusCode()).isEqualTo(404);
	}

	/** Sends a request like the hosting service does for a visitor of https://app.example.com. */
	private HttpResponse<String> getThroughHttps(String path) throws Exception {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
			.header("X-Forwarded-Proto", "https")
			.header("X-Forwarded-Host", "app.example.com")
			.build();
		try (HttpClient client = HttpClient.newHttpClient()) {
			return client.send(request, HttpResponse.BodyHandlers.ofString());
		}
	}

}

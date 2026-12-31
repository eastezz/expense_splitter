package io.github.eastezz.fairshare.frontend;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Checks the cache rules and file types with the small example files in src/test/resources/static.
 * It starts the real server on a free port, because MockMvc doesn't use the server's file types.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class FrontendFilesConfigTest {

	@LocalServerPort
	private int port;

	@Test
	void thePageIsAlwaysCheckedForANewerVersion() throws Exception {
		assertThat(header("/", "Cache-Control")).isEqualTo("no-cache");
		assertThat(header("/login", "Cache-Control")).isEqualTo("no-cache");
	}

	@Test
	void filesInAssetsAreKeptForAYear() throws Exception {
		assertThat(header("/assets/test.js", "Cache-Control")).isEqualTo("max-age=31536000, public, immutable");
	}

	@Test
	void theManifestHasItsOwnFileType() throws Exception {
		assertThat(header("/manifest.webmanifest", "Content-Type")).isEqualTo("application/manifest+json");
	}

	@Test
	void answersOfTheApiAreNeverSaved() throws Exception {
		assertThat(header("/api/health", "Cache-Control")).contains("no-store");
	}

	/** Loads the address from the running server and returns one header of the answer. */
	private String header(String path, String name) throws Exception {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build();
		try (HttpClient client = HttpClient.newHttpClient()) {
			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
			assertThat(response.statusCode()).isEqualTo(200);
			return response.headers().firstValue(name).orElse("");
		}
	}

}

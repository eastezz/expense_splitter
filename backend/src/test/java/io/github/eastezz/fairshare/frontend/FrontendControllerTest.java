package io.github.eastezz.fairshare.frontend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Every React page must open directly (a link or a page refresh), also without a login.
 * Google login is switched on with a made-up client, because Spring could then show its own page at /login.
 */
@SpringBootTest(properties = { "app.google.client-id=test-client", "app.google.client-secret=test-secret" })
@AutoConfigureMockMvc
class FrontendControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@ParameterizedTest
	@ValueSource(strings = { "/login", "/register", "/groups/1", "/groups/1/balances" })
	void reactPagesGetIndexHtml(String page) throws Exception {
		mockMvc.perform(get(page)).andExpect(status().isOk()).andExpect(forwardedUrl("/index.html"));
	}

	@Test
	void apiStillNeedsALogin() throws Exception {
		mockMvc.perform(get("/api/groups/1")).andExpect(status().isUnauthorized());
	}

}

package io.github.eastezz.fairshare.frontend;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Answers the addresses of the React pages when the backend also serves the frontend (online, step 14).
 * Pages like /groups/1 are not real files: every page is the same index.html, and React Router
 * looks at the address and shows the right page. The start page "/" already works without this,
 * because Spring Boot shows index.html there by itself.
 * A new page in App.tsx needs its address here too.
 */
@Controller
public class FrontendController {

	/** "forward" hands out index.html while the address in the browser stays the same. */
	@GetMapping({ "/login", "/register", "/groups/{groupId}", "/groups/{groupId}/balances" })
	public String reactPage() {
		return "forward:/index.html";
	}

}

package io.github.eastezz.fairshare.frontend;

import java.time.Duration;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * How long the browser may keep the files of the React app: the same rules as in frontend/nginx.conf.
 * All other files (index.html, sw.js, icons) get "no-cache" from application.properties.
 */
@Configuration
public class FrontendFilesConfig implements WebMvcConfigurer {

	/**
	 * The JavaScript and CSS files get a new name whenever their content changes,
	 * so the browser may keep them for a year without asking again.
	 */
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/assets/**")
			.addResourceLocations("classpath:/static/assets/")
			.setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable());
	}

}

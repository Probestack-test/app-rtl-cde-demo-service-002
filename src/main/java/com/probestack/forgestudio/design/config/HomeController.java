package com.probestack.forgestudio.design.config;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Set;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** ForgeCatalog serves all three layouts and the bundled openapi.yaml under /api-docs. */
@Controller
@ConditionalOnProperty(name = "forgecatalog.openapi-docs.enabled", havingValue = "true", matchIfMissing = true)
public class HomeController {
    private static final Set<String> DOCUMENTATION_PATHS = Set.of(
            "/",
            "/api-docs", "/api-docs/", "/api-docs/index.html",
            "/api-docs/v1", "/api-docs/v1/", "/api-docs/v1/index.html",
            "/api-docs/v2", "/api-docs/v2/", "/api-docs/v2/index.html",
            "/api-docs/v3", "/api-docs/v3/", "/api-docs/v3/index.html",
            "/api-docs/config.json", "/api-docs/openapi",
            "/api-docs/assets/catalog.mjs", "/api-docs/assets/catalog.css",
            "/api-docs/assets/logo.svg", "/api-docs/assets/favicon-32x32.png");

    public static boolean isDocumentationRequest(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return "GET".equals(request.getMethod()) && DOCUMENTATION_PATHS.contains(path);
    }

    @GetMapping("/")
    public String index() {
        return "redirect:/api-docs/";
    }

    @GetMapping(value = "/v3/api-docs", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Resource openApiJson() {
        return new ClassPathResource("openapi.json");
    }
}

package com.team.solar.content;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SitemapController {
    private static final List<String> STATIC_ROUTES =
            List.of("/", "/about", "/services", "/projects", "/calculator", "/contact");

    private final ContentService content;
    private final String baseUrl;

    public SitemapController(ContentService content, @Value("${app.base-url}") String baseUrl) {
        this.content = content;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @GetMapping(value = "/sitemap.xml", produces = "application/xml;charset=UTF-8")
    public String sitemap() {
        StringBuilder sb = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
                .append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        for (String r : STATIC_ROUTES) {
            sb.append("  <url><loc>").append(esc(baseUrl + r)).append("</loc></url>\n");
        }
        for (ContentPageResponse p : content.listPublished()) {
            sb.append("  <url><loc>").append(esc(baseUrl + "/pages/" + p.slug())).append("</loc>")
              .append("<lastmod>").append(p.updatedAt()).append("</lastmod></url>\n");
        }
        return sb.append("</urlset>\n").toString();
    }

    @GetMapping(value = "/robots.txt", produces = "text/plain;charset=UTF-8")
    public String robots() {
        return "User-agent: *\nDisallow: /sales\nDisallow: /api/\nSitemap: " + baseUrl + "/sitemap.xml\n";
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }
}

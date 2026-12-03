package com.team.solar.web;

import com.team.solar.content.ContentPageResponse;
import com.team.solar.content.ContentService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class WebsiteController {
    private static final List<SampleProject> SAMPLE_PROJECTS = List.of(
            new SampleProject("Sample Residential Rooftop", "Residential", "Sample City A (demo)", 5.0,
                    "Demo entry showing a typical home rooftop system."),
            new SampleProject("Sample Commercial Office", "Commercial", "Sample City B (demo)", 40.0,
                    "Demo entry showing a mid-size commercial rooftop system."),
            new SampleProject("Sample Factory Roof", "Industrial", "Sample City C (demo)", 250.0,
                    "Demo entry showing a large industrial rooftop system."));

    private final ContentService content;

    public WebsiteController(ContentService content) { this.content = content; }

    @GetMapping("/") public String index() { return "index"; }
    @GetMapping("/about") public String about() { return "about"; }
    @GetMapping("/services") public String services() { return "services"; }
    @GetMapping("/contact") public String contact() { return "contact"; }
    @GetMapping("/calculator") public String calculator() { return "calculator"; }

    @GetMapping("/projects")
    public String projects(Model model) {
        model.addAttribute("projects", SAMPLE_PROJECTS);
        model.addAttribute("demoNotice", "These are sample/demo projects, not completed company installations.");
        return "projects";
    }

    /** Sales pipeline dashboard. Access restricted to SALES/ADMIN in SecurityConfig. */
    @GetMapping("/sales") public String sales() { return "sales"; }

    @GetMapping("/pages/{slug}")
    public String page(@PathVariable String slug, Model model) {
        ContentPageResponse p = content.findPublished(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("page", p);
        return "content-page";
    }
}

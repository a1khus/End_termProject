package com.team.solar.config;

import com.team.solar.content.ContentPage;
import com.team.solar.content.ContentPageRepository;
import com.team.solar.estimate.PricingRule;
import com.team.solar.estimate.PricingRuleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final PricingRuleRepository rules;
    private final ContentPageRepository pages;

    public DataSeeder(PricingRuleRepository rules, ContentPageRepository pages) {
        this.rules = rules;
        this.pages = pages;
    }

    @Override
    public void run(String... args) {
        if (rules.count() == 0) {
            PricingRule r = new PricingRule();
            r.setName("Default (placeholder assumptions - review before demo)");
            r.setActive(true);
            r.setPanelWattage(400);
            r.setPanelAreaSqm(2.0);
            r.setUsableFactor(0.70);
            r.setPeakSunHours(5.0);
            r.setPerformanceRatio(0.80);
            r.setCostPerKw(55000);
            r.setTariffPerKwh(8.0);
            r.setCurrency("INR");
            rules.save(r);
        }
        if (pages.count() == 0) {
            pages.save(page("solar-faq", "Solar FAQ",
                    "Sample content. Edit or replace this page from the admin CMS API."));
            pages.save(page("how-estimates-work", "How Our Estimates Work",
                    "We draw your roof, apply usable-area and panel assumptions, then estimate generation, cost and savings. Figures are indicative, not a quote."));
        }
    }

    private ContentPage page(String slug, String title, String body) {
        ContentPage p = new ContentPage();
        p.setSlug(slug);
        p.setTitle(title);
        p.setBody(body);
        p.setPublished(true);
        return p;
    }
}

package com.ps07.solar.lead.controller;

import com.ps07.solar.lead.model.LeadStage;
import com.ps07.solar.lead.service.LeadService;

import org.springframework.context.annotation.Profile;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@Profile("!demo")
@RequestMapping("/sales/leads")
class SalesController {

    private final LeadService leads;

    SalesController(LeadService leads) {
        this.leads = leads;
    }

    @GetMapping
    String dashboard(@RequestParam(name = "q", defaultValue = "") String query,
            @RequestParam(required = false) LeadStage stage, Model model) {
        model.addAttribute("leads", leads.findAll(query, stage));
        model.addAttribute("stats", leads.stats());
        model.addAttribute("stages", LeadStage.values());
        model.addAttribute("query", query);
        model.addAttribute("selectedStage", stage);
        return "lead/dashboard";
    }

    @GetMapping("/{id}")
    String detail(@PathVariable long id, Model model) {
        model.addAttribute("lead", leads.findById(id));
        model.addAttribute("stages", LeadStage.values());
        return "lead/detail";
    }

    @PostMapping("/{id}/stage")
    String updateStage(@PathVariable long id, @RequestParam LeadStage stage,
            @RequestParam(defaultValue = "dashboard") String returnTo,
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(required = false) LeadStage filterStage, RedirectAttributes redirect) {
        try {
            leads.updateStage(id, stage);
            redirect.addFlashAttribute("stageUpdated", true);
        } catch (OptimisticLockingFailureException exception) {
            redirect.addFlashAttribute("stageError", "This lead changed. Check its current stage and try again.");
        }
        if ("details".equals(returnTo)) {
            redirect.addAttribute("id", id);
            return "redirect:/sales/leads/{id}";
        }
        if (query != null && !query.isBlank()) {
            redirect.addAttribute("q", query);
        }
        if (filterStage != null) {
            redirect.addAttribute("stage", filterStage.name());
        }
        return "redirect:/sales/leads";
    }
}

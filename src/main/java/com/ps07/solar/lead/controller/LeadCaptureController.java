package com.ps07.solar.lead.controller;

import com.ps07.solar.lead.dto.LeadRequest;
import com.ps07.solar.lead.service.LeadService;
import com.ps07.solar.lead.service.LeadSubmissionLimiter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.TransactionException;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@Profile("!demo")
@RequestMapping("/leads/new")
class LeadCaptureController {

    private static final Logger LOGGER = LoggerFactory.getLogger(LeadCaptureController.class);
    private static final String CAPTURE = "lead/capture";

    private final LeadService leads;
    private final LeadSubmissionLimiter limiter;

    LeadCaptureController(LeadService leads, LeadSubmissionLimiter limiter) {
        this.leads = leads;
        this.limiter = limiter;
    }

    @GetMapping
    String capture(Model model) {
        model.addAttribute("leadRequest", new LeadRequest(null, null, null, null, null, null, null, null));
        return CAPTURE;
    }

    @PostMapping
    String submit(@Valid @ModelAttribute("leadRequest") LeadRequest lead, BindingResult errors,
            @RequestParam(defaultValue = "") String website, HttpServletRequest request, HttpServletResponse response,
            RedirectAttributes redirect) {
        if (!website.isBlank() || lead == null) {
            errors.reject("lead.invalid", "Check the submitted values and try again.");
        } else if (lead.location() == null) {
            errors.rejectValue("location", "lead.location.required", "Enter your city or location.");
        }
        if (errors.hasErrors()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return CAPTURE;
        }
        if (!limiter.allow(request.getRemoteAddr())) {
            errors.reject("lead.limit", "Too many requests. Try again in a minute.");
            response.setStatus(429);
            return CAPTURE;
        }
        try {
            leads.create(new LeadRequest(lead.name(), lead.email(), lead.phone(), lead.location(),
                    lead.monthlyElectricityBill(), lead.rooftopArea(), lead.message(), null));
        } catch (DataAccessException | TransactionException exception) {
            LOGGER.warn("Lead capture could not save a request.", exception);
            errors.reject("lead.unavailable", "We could not save your request. Try again shortly.");
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return CAPTURE;
        }
        redirect.addFlashAttribute("leadSubmitted", true);
        return "redirect:/leads/new";
    }
}

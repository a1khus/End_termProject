package com.team.solar;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BackendIntegrationTest {

    @Autowired MockMvc mvc;

    private static final String LEAD_JSON = """
            {"name":"Asha","email":"asha@example.com","phone":"+91 98765 43210","city":"Mathura","message":"Hi"%s}""";

    @Test @WithAnonymousUser
    void anonymousCanEstimateAndSubmitLead_butNotReadLeads() throws Exception {
        mvc.perform(post("/api/estimates").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roofAreaSqm\":100}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.panelCount").value(35))
                .andExpect(jsonPath("$.systemCapacityKw").value(14.0))
                .andExpect(jsonPath("$.dailyKwh").value(56.0));

        mvc.perform(post("/api/leads").contentType(MediaType.APPLICATION_JSON)
                        .content(String.format(LEAD_JSON, "")))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/leads")).andExpect(result -> {
            int s = result.getResponse().getStatus();
            if (s == 200) throw new AssertionError("Anonymous user must not read leads");
        });
    }

    @Test @WithAnonymousUser
    void polygonEstimateWorks() throws Exception {
        String poly = "{\"polygon\":[{\"lat\":0,\"lng\":0},{\"lat\":0,\"lng\":0.0003},"
                + "{\"lat\":0.0003,\"lng\":0.0003},{\"lat\":0.0003,\"lng\":0}]}";
        mvc.perform(post("/api/estimates").contentType(MediaType.APPLICATION_JSON).content(poly))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roofAreaSqm").value(org.hamcrest.Matchers.greaterThan(1000.0)));
    }

    @Test @WithAnonymousUser
    void invalidInputsAreRejected() throws Exception {
        mvc.perform(post("/api/estimates").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/estimates").contentType(MediaType.APPLICATION_JSON).content("{\"roofAreaSqm\":-5}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/leads").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"bad\",\"phone\":\"x\",\"city\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test @WithAnonymousUser
    void honeypotLeadIsSilentlyDropped() throws Exception {
        mvc.perform(post("/api/leads").contentType(MediaType.APPLICATION_JSON)
                        .content(String.format(LEAD_JSON, ",\"website\":\"http://spam\"")))
                .andExpect(status().isAccepted());
    }

    @Test @WithMockUser(roles = "SALES")
    void estimateBackedLeadMovesThroughPipeline() throws Exception {
        String est = mvc.perform(post("/api/estimates").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roofAreaSqm\":100}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int estimateId = JsonPath.read(est, "$.id");

        String lead = mvc.perform(post("/api/leads").contentType(MediaType.APPLICATION_JSON)
                        .content(String.format(LEAD_JSON, ",\"estimateId\":" + estimateId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stage").value("NEW"))
                .andExpect(jsonPath("$.estimateSnapshot.panelCount").value(35))
                .andReturn().getResponse().getContentAsString();
        int leadId = JsonPath.read(lead, "$.id");

        mvc.perform(patch("/api/leads/" + leadId + "/stage").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"stage\":\"QUALIFIED\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.stage").value("QUALIFIED"));

        mvc.perform(patch("/api/leads/" + leadId + "/stage").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"stage\":\"NOPE\"}"))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/api/leads").param("q", "mathura").param("stage", "QUALIFIED"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));

        mvc.perform(get("/api/leads/stats"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").isNumber())
                .andExpect(jsonPath("$.withEstimate").isNumber());
    }

    @Test @WithMockUser(roles = "SALES")
    void salesCannotUseAdminCms() throws Exception {
        mvc.perform(get("/api/admin/pages")).andExpect(status().isForbidden());
    }

    @Test @WithMockUser(roles = "ADMIN")
    void adminCmsFlowFeedsSitemap() throws Exception {
        String body = "{\"slug\":\"test-page\",\"title\":\"Test\",\"body\":\"Hello\",\"published\":true}";
        mvc.perform(post("/api/admin/pages").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/admin/pages").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/admin/pages").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"slug\":\"Bad Slug!\",\"title\":\"x\",\"body\":\"x\",\"published\":true}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/sitemap.xml")).andExpect(status().isOk())
                .andExpect(content().string(containsString("/pages/test-page")))
                .andExpect(content().string(containsString("/calculator")));
        mvc.perform(get("/pages/test-page")).andExpect(status().isOk());
        mvc.perform(get("/pages/does-not-exist")).andExpect(status().isNotFound());
    }

    @Test @WithAnonymousUser
    void publicRoutesRender() throws Exception {
        for (String r : new String[]{"/", "/about", "/services", "/projects", "/contact", "/calculator", "/robots.txt"}) {
            mvc.perform(get(r)).andExpect(status().isOk());
        }
    }
}

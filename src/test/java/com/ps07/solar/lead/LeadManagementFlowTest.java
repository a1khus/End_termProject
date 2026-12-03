package com.ps07.solar.lead;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ps07.solar.lead.model.LeadEstimateSnapshot;
import com.ps07.solar.lead.service.LeadEstimateLookup;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.math.BigDecimal;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=${LEAD_TEST_DB_URL:jdbc:h2:mem:lead_management_test;MODE=MySQL;DB_CLOSE_DELAY=-1}",
        "spring.datasource.username=${LEAD_TEST_DB_USERNAME:sa}",
        "spring.datasource.password=${LEAD_TEST_DB_PASSWORD:}",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Import(LeadManagementFlowTest.EstimateLookupConfiguration.class)
class LeadManagementFlowTest {

    private static final String SALES_USERNAME = "lead-flow-test";
    private static final String SALES_PASSWORD = UUID.randomUUID().toString();
    private static final String SALES_AUTHORIZATION = "Basic " + Base64.getEncoder().encodeToString(
            (SALES_USERNAME + ":" + SALES_PASSWORD).getBytes(StandardCharsets.UTF_8));
    private static final Pattern CSRF_FIELD = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    private final HttpClient client = HttpClient.newBuilder()
            .cookieHandler(new CookieManager())
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Autowired
    private ObjectMapper objectMapper;

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void configureSalesAccount(DynamicPropertyRegistry properties) {
        properties.add("spring.security.user.name", () -> SALES_USERNAME);
        properties.add("spring.security.user.password", () -> SALES_PASSWORD);
    }

    @Test
    void storesLeadAndTracksItThroughTheSalesPipeline() throws Exception {
        JsonNode initialStats = stats();
        HttpResponse<String> response = postJson("/api/leads", """
                {
                  "name": "Asha Patel",
                  "email": "asha@example.test",
                  "phone": "+91 90000 01001",
                  "location": "Pune",
                  "monthlyElectricityBill": 2710.50,
                  "rooftopArea": 62.75,
                  "message": "Please call after 4 PM."
                }
                """);
        assertThat(response.statusCode()).isEqualTo(201);
        JsonNode created = json(response);
        assertThat(created.path("id").longValue()).isPositive();
        assertThat(created.path("leadId").textValue()).isNotBlank();
        assertThat(created.path("stage").asText()).isEqualTo("NEW");
        assertThat(created.path("createdAt").asText()).isNotBlank();
        assertThat(created.path("updatedAt").asText()).isNotBlank();

        String leadPath = "/api/leads/" + created.path("id").asLong();
        JsonNode saved = json(getSales(leadPath));
        assertThat(saved.path("name").asText()).isEqualTo("Asha Patel");
        assertThat(saved.path("email").asText()).isEqualTo("asha@example.test");
        assertThat(saved.path("phone").asText()).isEqualTo("+91 90000 01001");
        assertThat(saved.path("location").asText()).isEqualTo("Pune");
        assertThat(saved.path("monthlyElectricityBill").decimalValue()).isEqualByComparingTo("2710.50");
        assertThat(saved.path("rooftopArea").decimalValue()).isEqualByComparingTo("62.75");
        assertThat(saved.path("message").asText()).isEqualTo("Please call after 4 PM.");

        assertThat(json(getSales("/api/leads")).findValuesAsText("leadId"))
                .contains(created.path("leadId").asText());
        for (String query : List.of("asha", "asha@example.test", "9000001001")) {
            JsonNode filtered = json(getSales("/api/leads?query=" + encode(query) + "&stage=NEW"));
            assertThat(filtered.findValuesAsText("leadId")).containsExactly(created.path("leadId").asText());
        }

        JsonNode newStats = stats();
        assertThat(newStats.path("total").asLong()).isEqualTo(initialStats.path("total").asLong() + 1);
        assertThat(stageCount(newStats, "NEW")).isEqualTo(stageCount(initialStats, "NEW") + 1);
        assertThat(request("PUT", leadPath + "/stage", "application/json", "{\"stage\":\"UNKNOWN\"}", true)
                .statusCode()).isEqualTo(400);
        for (String stage : List.of("CONTACTED", "QUALIFIED", "PROPOSAL", "WON")) {
            HttpResponse<String> updated = request("PUT", leadPath + "/stage", "application/json",
                    "{\"stage\":\"" + stage + "\"}", true);
            assertThat(updated.statusCode()).isEqualTo(200);
            assertThat(json(updated).path("stage").asText()).isEqualTo(stage);
        }

        JsonNode won = json(getSales(leadPath));
        assertThat(won.path("stage").asText()).isEqualTo("WON");
        assertThat(won.path("createdAt").asText()).isEqualTo(saved.path("createdAt").asText());
        assertThat(won.path("updatedAt").asText()).isNotEqualTo(saved.path("updatedAt").asText());
        assertThat(json(getSales("/api/leads?query=asha&stage=NEW")).size()).isZero();
        JsonNode wonStats = stats();
        assertThat(wonStats.path("total").asLong()).isEqualTo(newStats.path("total").asLong());
        assertThat(stageCount(wonStats, "NEW")).isEqualTo(stageCount(initialStats, "NEW"));
        assertThat(stageCount(wonStats, "WON")).isEqualTo(stageCount(initialStats, "WON") + 1);
        assertThat(wonStats.path("byStage").size()).isEqualTo(6);
    }

    @Test
    void rejectsInvalidCustomerInformationWithoutCreatingLeads() throws Exception {
        long initialTotal = stats().path("total").asLong();
        for (String invalidLead : List.of(
                "{}",
                """
                {"name":"Ira Shah","email":"not-an-email","phone":"9000001002","location":"Pune"}
                """,
                """
                {"name":"Ira Shah","email":"ira@example.test","phone":"123","location":"Pune"}
                """,
                """
                {"name":"Ira Shah","email":"ira@example.test","phone":"9000001002","location":"Pune",
                 "monthlyElectricityBill":-150}
                """,
                """
                {"name":"Ira Shah","email":"ira@example.test","phone":"9000001002"}
                """)) {
            HttpResponse<String> invalidSubmission = postJson("/api/leads", invalidLead);
            assertThat(invalidSubmission.statusCode()).isEqualTo(400);
            assertThat(json(invalidSubmission).path("message").asText()).isNotBlank();
        }
        assertThat(stats().path("total").asLong()).isEqualTo(initialTotal);
    }

    @Test
    void acceptsExistingEstimatorQuoteRequestAndPersistsTheServerEstimateSnapshot() throws Exception {
        String quote = """
                {
                  "estimateId": "estimate-sample-01",
                  "name": "Noor Khan",
                  "email": "noor@example.test",
                  "phone": "+91 90000 01003"
                }
                """;
        assertThat(postJson("/api/leads", quote.replace("estimate-sample-01", "estimate-missing")).statusCode())
                .isEqualTo(400);
        HttpResponse<String> response = postJson("/api/leads", quote);
        assertThat(response.statusCode()).isEqualTo(201);
        JsonNode created = json(response);
        assertThat(created.path("leadId").textValue()).isNotBlank();

        String leadPath = "/api/leads/" + created.path("id").asLong();
        JsonNode saved = json(getSales(leadPath));
        assertThat(saved.path("estimateId").asText()).isEqualTo("estimate-sample-01");
        JsonNode snapshot = saved.path("estimateSnapshot");
        assertThat(snapshot.path("roofAreaSqM").decimalValue()).isEqualByComparingTo("48.6");
        assertThat(snapshot.path("panelCount").asInt()).isEqualTo(12);
        assertThat(snapshot.path("annualSavings").decimalValue()).isEqualByComparingTo("54000");
        assertThat(snapshot.path("currency").asText()).isEqualTo("INR");
        HttpResponse<String> lost = request("PATCH", leadPath + "/stage", "application/json",
                "{\"stage\":\"LOST\"}", true);
        assertThat(lost.statusCode()).isEqualTo(200);
        assertThat(json(getSales(leadPath)).path("stage").asText()).isEqualTo("LOST");
    }

    @Test
    void protectsSalesRoutesAndReturnsNotFoundForMissingLead() throws Exception {
        assertThat(request("GET", "/api/leads", null, null, false).statusCode()).isEqualTo(401);
        assertThat(request("GET", "/sales/leads", null, null, false).statusCode()).isEqualTo(401);
        assertThat(request("PUT", "/api/leads/1/stage", "application/json", "{\"stage\":\"WON\"}", false)
                .statusCode()).isEqualTo(401);
        assertThat(getSales("/api/leads/999999").statusCode()).isEqualTo(404);
        assertThat(request("PUT", "/api/leads/999999/stage", "application/json", "{\"stage\":\"WON\"}", true)
                .statusCode()).isEqualTo(404);
    }

    @Test
    void rendersTheCaptureFormAndShowsTheSubmittedLeadInTheSalesDashboard() throws Exception {
        long initialTotal = stats().path("total").asLong();
        HttpResponse<String> capture = request("GET", "/leads/new", null, null, false);
        assertThat(capture.statusCode()).isEqualTo(200);
        assertThat(capture.body()).contains("Monthly electricity bill (\u20B9)", "Rooftop area (m\u00B2)");
        String csrf = csrfToken(capture.body());
        String fields = "name=Riya+Sen&email=riya%40example.test&phone=9000001004&location=Thane&message=Apartment+roof";
        String form = "_csrf=" + encode(csrf) + "&" + fields;

        assertThat(postCapture(fields).statusCode()).isEqualTo(403);
        assertThat(postCapture(form + "&website=spam.example").statusCode()).isEqualTo(400);
        HttpResponse<String> invalidBill = postCapture(form + "&monthlyElectricityBill=not-a-number");
        assertThat(invalidBill.statusCode()).isEqualTo(400);
        assertThat(invalidBill.body()).contains("id=\"monthlyBill-error\"", "aria-invalid=\"true\"",
                "Enter a valid monthly electricity bill.", "value=\"Riya Sen\"");
        assertThat(stats().path("total").asLong()).isEqualTo(initialTotal);

        HttpResponse<String> submitted = postCapture(form);
        assertThat(submitted.statusCode()).isIn(302, 303);
        String location = submitted.headers().firstValue("Location").orElseThrow();
        HttpResponse<String> confirmation = request("GET", location, null, null, false);
        assertThat(confirmation.statusCode()).isEqualTo(200);
        assertThat(confirmation.body()).contains("Quote request received.");
        assertThat(request("GET", location, null, null, false).statusCode()).isEqualTo(200);
        assertThat(stats().path("total").asLong()).isEqualTo(initialTotal + 1);

        HttpResponse<String> dashboard = getSales("/sales/leads?q=riya&stage=NEW");
        assertThat(dashboard.statusCode()).isEqualTo(200);
        assertThat(dashboard.body()).contains("Riya Sen", "riya@example.test", "9000001004", "Thane");
        long id = json(getSales("/api/leads?query=riya")).get(0).path("id").asLong();
        String detailPath = "/sales/leads/" + id;
        HttpResponse<String> detail = getSales(detailPath);
        assertThat(detail.statusCode()).isEqualTo(200);
        assertThat(detail.body()).contains("Riya Sen", "Apartment roof");

        HttpResponse<String> updated = request("POST", detailPath + "/stage", "application/x-www-form-urlencoded",
                "_csrf=" + encode(csrfToken(detail.body())) + "&stage=CONTACTED&returnTo=details", true);
        assertThat(updated.statusCode()).isIn(302, 303);
        assertThat(json(getSales("/api/leads/" + id)).path("stage").asText()).isEqualTo("CONTACTED");
    }

    private JsonNode stats() throws Exception {
        HttpResponse<String> response = getSales("/api/leads/stats");
        assertThat(response.statusCode()).isEqualTo(200);
        return json(response);
    }

    private long stageCount(JsonNode stats, String stage) {
        return stats.path("byStage").path(stage).asLong();
    }

    private HttpResponse<String> postJson(String path, String body) throws Exception {
        return request("POST", path, "application/json", body, false);
    }

    private HttpResponse<String> postCapture(String body) throws Exception {
        return request("POST", "/leads/new", "application/x-www-form-urlencoded", body, false);
    }

    private HttpResponse<String> getSales(String path) throws Exception {
        return request("GET", path, null, null, true);
    }

    private JsonNode json(HttpResponse<String> response) throws Exception {
        return objectMapper.readTree(response.body());
    }

    private HttpResponse<String> request(String method, String path, String contentType, String body, boolean sales)
            throws Exception {
        URI server = URI.create("http://localhost:" + port);
        HttpRequest.Builder request = HttpRequest.newBuilder(server.resolve(path))
                .timeout(Duration.ofSeconds(10))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        if (contentType != null) {
            request.header("Content-Type", contentType);
        }
        if (sales) {
            request.header("Authorization", SALES_AUTHORIZATION);
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String csrfToken(String html) {
        var csrf = CSRF_FIELD.matcher(html);
        assertThat(csrf.find()).as("rendered CSRF field").isTrue();
        return csrf.group(1);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class EstimateLookupConfiguration {

        @Bean
        LeadEstimateLookup testEstimateLookup() {
            LeadEstimateSnapshot snapshot = new LeadEstimateSnapshot(
                    new BigDecimal("48.6"), 12, new BigDecimal("5.4"), new BigDecimal("7560"),
                    new BigDecimal("265000"), new BigDecimal("54000"), "INR");
            return estimateId -> "estimate-sample-01".equals(estimateId) ? Optional.of(snapshot) : Optional.empty();
        }
    }
}

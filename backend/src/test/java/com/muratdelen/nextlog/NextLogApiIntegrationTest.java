package com.muratdelen.nextlog;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:nextlog;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "nextlog.security.enabled=false",
        "nextlog.ingest.security-enabled=true",
        "nextlog.ingest.api-key=test-api-key"
})
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class NextLogApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private static final String KEY = "X-NextLog-Api-Key";

    @Test
    @Order(1)
    void ingestRequiresApiKey() throws Exception {
        mvc.perform(post("/api/audit-events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"module":"nextid","action":"LOGIN","status":"SUCCESS"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(2)
    void createsAndListsMaskedAuditEvent() throws Exception {
        mvc.perform(post("/api/audit-events")
                        .header(KEY, "test-api-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "module":"nextid",
                                  "eventType":"AUTHENTICATION",
                                  "action":"LOGIN",
                                  "actorUsername":"demo",
                                  "actorEmail":"demo.user@example.com",
                                  "status":"SUCCESS",
                                  "message":"password=secret token=abc 12345678901 demo.user@example.com",
                                  "metadataJson":"{\\"authorization\\":\\"Bearer abc\\"}"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.action").value("LOGIN_SUCCESS"))
                .andExpect(jsonPath("$.message", not(containsString("secret"))))
                .andExpect(jsonPath("$.message", not(containsString("12345678901"))))
                .andExpect(jsonPath("$.actorEmail").value("d***@example.com"));

        mvc.perform(get("/api/audit-events").param("module", "nextid"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @Order(3)
    void completesIncidentReadActionAndResolveFlow() throws Exception {
        String body = mvc.perform(post("/api/developer-incidents")
                        .header(KEY, "test-api-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "module":"nextlife",
                                  "environment":"test",
                                  "severity":"ERROR",
                                  "title":"API hatası",
                                  "message":"authorization=Bearer-secret",
                                  "endpoint":"/api/users",
                                  "httpMethod":"GET",
                                  "httpStatus":500,
                                  "requestId":"req-1",
                                  "correlationId":"corr-1",
                                  "username":"developer"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andReturn().getResponse().getContentAsString();
        JsonNode created = mapper.readTree(body);
        long id = created.get("id").asLong();

        mvc.perform(post("/api/developer-incidents/{id}/read", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"readByUserId\":\"u1\",\"readByUsername\":\"developer\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READ"))
                .andExpect(jsonPath("$.firstReadByUsername").value("developer"));

        mvc.perform(post("/api/developer-incidents/{id}/actions", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"actionByUserId":"u1","actionByUsername":"developer",
                                 "actionType":"FIX_STARTED","description":"Düzeltme başladı"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.actionType").value("FIX_STARTED"));

        mvc.perform(post("/api/developer-incidents/{id}/resolve", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"resolvedByUserId":"u1","resolvedByUsername":"developer",
                                 "resolutionDescription":"Yapılandırma düzeltildi"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.resolutionNote").value("Yapılandırma düzeltildi"));

        mvc.perform(get("/api/developer-incidents/{id}/actions", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    @Order(4)
    void returnsDashboardSummary() throws Exception {
        mvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAuditEvents", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.resolvedIncidentCount", greaterThanOrEqualTo(1)));

        mvc.perform(get("/api/dashboard/online-users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.activeUserCount").value(0))
                .andExpect(jsonPath("$.users", hasSize(0)));
    }
}

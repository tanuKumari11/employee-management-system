package com.roleflow;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Starts the whole application with sample data and calls the real API. MySqlTest runs the same tests on MySQL. */
@SpringBootTest
@AutoConfigureMockMvc
class ApiTest {

    private static final String AUTH = "Authorization";
    private static final YearMonth THIS_MONTH = YearMonth.now(ZoneId.of("Asia/Kolkata"));

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    @Test
    void eachRoleSeesOnlyWhatItShould() throws Exception {
        mvc.perform(get("/api/employees")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/employees").header(AUTH, as("EMPLOYEE"))).andExpect(status().isForbidden());
        mvc.perform(post("/api/payroll/" + THIS_MONTH).header(AUTH, as("EMPLOYEE"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/dashboard").header(AUTH, as("EMPLOYEE"))).andExpect(jsonPath("$.company").isEmpty());
        mvc.perform(get("/api/dashboard").header(AUTH, as("HR"))).andExpect(jsonPath("$.company.lastDays.length()").value(14));

        JsonNode days = read("/api/attendance?month=" + THIS_MONTH.minusMonths(1), "EMPLOYEE");
        assertTrue(days.size() > 10);
        days.forEach(d -> assertEquals("EMP001", d.get("code").asText()));
    }

    @Test
    void adminAddsSomeoneWhoLogsInAndIsRemoved() throws Exception {
        String admin = as("ADMIN");
        Map<String, Object> details = Map.of("name", "Meera Das", "department", "Support", "role", "EMPLOYEE", "monthlySalary", 25000);
        String body = json.writeValueAsString(Map.of("code", "emp900", "password", "a-long-password", "details", details));
        String created = mvc.perform(post("/api/employees").header(AUTH, admin).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        mvc.perform(post("/api/employees").header(AUTH, admin).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/employees").param("search", "MEERA").header(AUTH, admin)).andExpect(jsonPath("$.total").value(1));
        mvc.perform(get("/api/employees").param("search", "%").header(AUTH, admin)).andExpect(jsonPath("$.total").value(0));

        String login = json.writeValueAsString(Map.of("code", "EMP900", "password", "a-long-password"));
        String meera = token(mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(login))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        mvc.perform(get("/api/me").header(AUTH, meera)).andExpect(jsonPath("$.name").value("Meera Das"));

        mvc.perform(delete("/api/employees/" + json.readTree(created).get("id").asLong()).header(AUTH, admin))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/me").header(AUTH, meera)).andExpect(status().isUnauthorized()); // her old token is useless now
    }

    @Test
    void hrCannotMakeAnAdmin() throws Exception {
        long id = read("/api/employees?search=EMP002", "HR").get("employees").get(0).get("id").asLong();
        String body = json.writeValueAsString(Map.of("name", "Priya", "department", "Marketing", "role", "ADMIN", "monthlySalary", 1));
        mvc.perform(put("/api/employees/" + id).header(AUTH, as("HR")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void tapChecksInOnce() throws Exception {
        String user = as("EMPLOYEE");
        mvc.perform(post("/api/attendance/tap").header(AUTH, user)).andExpect(status().isOk())
                .andExpect(jsonPath("$.checkIn").exists());
        mvc.perform(post("/api/attendance/tap").header(AUTH, user)).andExpect(status().isConflict());
    }

    @Test
    void payrollCanRunAgainWithoutPayingTwice() throws Exception {
        String hr = as("HR");
        mvc.perform(post("/api/payroll/" + THIS_MONTH).header(AUTH, hr)).andExpect(status().isOk());
        int first = read("/api/payroll/" + THIS_MONTH, "HR").size();
        mvc.perform(post("/api/payroll/" + THIS_MONTH).header(AUTH, hr)).andExpect(status().isOk());
        assertEquals(first, read("/api/payroll/" + THIS_MONTH, "HR").size());
        mvc.perform(post("/api/payroll/" + THIS_MONTH.plusMonths(1)).header(AUTH, hr)).andExpect(status().isBadRequest());
    }

    @Test
    void employeeDownloadsOnlyTheirOwnPayslip() throws Exception {
        String user = as("EMPLOYEE");
        long own = read("/api/payslips", "EMPLOYEE").get(0).get("id").asLong();
        byte[] pdf = mvc.perform(get("/api/payslips/" + own + "/pdf").header(AUTH, user))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        try (PDDocument document = Loader.loadPDF(pdf)) {
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains("Rohit Gupta") && text.contains("Net salary"), text);
        }
        for (JsonNode slip : read("/api/payroll/" + THIS_MONTH.minusMonths(1), "HR")) {
            if (!slip.get("code").asText().equals("EMP001")) {
                mvc.perform(get("/api/payslips/" + slip.get("id").asLong() + "/pdf").header(AUTH, user))
                        .andExpect(status().isNotFound());
            }
        }
    }

    @Test
    void employeeMovesOnlyTheirOwnTasks() throws Exception {
        String user = as("EMPLOYEE");
        for (JsonNode task : read("/api/tasks", "HR")) {
            boolean own = task.get("assigneeCode").asText().equals("EMP001");
            mvc.perform(patch("/api/tasks/" + task.get("id").asLong()).header(AUTH, user)
                            .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"IN_PROGRESS\"}"))
                    .andExpect(own ? status().isNoContent() : status().isForbidden());
        }
    }

    private JsonNode read(String path, String role) throws Exception {
        return json.readTree(mvc.perform(get(path).header(AUTH, as(role))).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    private String as(String role) throws Exception {
        return token(mvc.perform(post("/api/auth/demo").contentType(MediaType.APPLICATION_JSON)
                .content("{\"role\":\"" + role + "\"}")).andReturn().getResponse().getContentAsString());
    }

    private String token(String response) throws Exception {
        return "Bearer " + json.readTree(response).get("token").asText();
    }
}

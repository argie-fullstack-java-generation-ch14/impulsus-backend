package com.impulsus.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public abstract class ApiTestSupport {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected JdbcTemplate jdbc;

    protected long adminId;
    protected long secondUserId;

    @BeforeEach
    protected void resetDatabase() {
        jdbc.execute("DELETE FROM task_comments");
        jdbc.execute("DELETE FROM tasks");
        jdbc.execute("DELETE FROM users");
        jdbc.update("INSERT INTO users (name, email, password, role, src, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)",
                "Argie Rincon", "argie@impulsus.com", "PLACEHOLDER", "ADMIN", "avatar.svg");
        jdbc.update("INSERT INTO users (name, email, password, role, src, created_at) "
                        + "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)",
                "Luis User", "luis@impulsus.com", "PLACEHOLDER", "USER", "luis.svg");
        adminId = jdbc.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, "argie@impulsus.com");
        secondUserId = jdbc.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, "luis@impulsus.com");
    }

    protected String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    protected Map<String, Object> taskPayload(String title, String description, Long userId,
                                              String dueDate, String status, String category,
                                              List<String> tags) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("title", title);
        body.put("description", description);
        body.put("userId", userId);
        body.put("dueDate", dueDate);
        body.put("status", status);
        body.put("category", category);
        body.put("tags", tags);
        return body;
    }

    protected JsonNode createTask(String title, String description, Long userId,
                                  String dueDate, String status, String category,
                                  List<String> tags) throws Exception {
        MvcResult result = mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(taskPayload(title, description, userId, dueDate, status, category, tags))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    protected JsonNode createDefaultTask(String status) throws Exception {
        return createTask("Tarea de prueba", "Descripción suficientemente larga", adminId,
                "15/12/2026", status, "proposito-carrera", List.of("urgente"));
    }
}

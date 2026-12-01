package com.impulsus;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MySqlPersistenceTest {

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("impulsus");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
        registry.add("spring.flyway.enabled", () -> "false");
        registry.add("spring.sql.init.mode", () -> "never");
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    JdbcTemplate jdbc;

    static Long taskId;

    @BeforeEach
    void ensureUser() {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, "argie@impulsus.com");
        if (count == null || count == 0) {
            jdbc.update("INSERT INTO users (name, email, password, role, src, created_at) "
                            + "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)",
                    "Argie Rincon", "argie@impulsus.com", "PLACEHOLDER", "ADMIN", "avatar.svg");
        }
    }

    @Test
    @Order(1)
    void persistsTaskAndCommentInMySql() throws Exception {
        Long userId = jdbc.queryForObject(
                "SELECT id FROM users WHERE email = ?", Long.class, "argie@impulsus.com");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("title", "Preparar clase");
        body.put("description", "Revisar el material del sprint");
        body.put("userId", userId);
        body.put("dueDate", "15/12/2026");
        body.put("status", "in-progress");
        body.put("category", "proposito-carrera");
        body.put("tags", List.of("urgente", "backend"));

        String response = mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        JsonNode task = objectMapper.readTree(response);
        taskId = task.get("id").asLong();

        mvc.perform(post("/api/tasks/{id}/comments", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Primer comentario\"}"))
                .andExpect(status().isCreated());

        Map<String, Object> row = jdbc.queryForMap(
                "SELECT due_date, tags FROM tasks WHERE id = ?", taskId);
        assertThat(row.get("due_date").toString()).isEqualTo("2026-12-15");
        assertThat(row.get("tags").toString()).contains("urgente").contains("backend");

        Integer comments = jdbc.queryForObject(
                "SELECT COUNT(*) FROM task_comments WHERE task_id = ?", Integer.class, taskId);
        assertThat(comments).isEqualTo(1);
    }

    @Test
    @Order(2)
    void readsPersistedTaskAfterContextRestart() throws Exception {
        assertThat(taskId).isNotNull();

        mvc.perform(get("/api/tasks/{id}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Preparar clase"))
                .andExpect(jsonPath("$.status").value("in-progress"))
                .andExpect(jsonPath("$.dueDate").value("15/12/2026"))
                .andExpect(jsonPath("$.tags[0]").value("urgente"))
                .andExpect(jsonPath("$.comments.length()").value(1))
                .andExpect(jsonPath("$.comments[0].text").value("Primer comentario"));
    }
}

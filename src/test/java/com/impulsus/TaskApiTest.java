package com.impulsus;

import com.fasterxml.jackson.databind.JsonNode;
import com.impulsus.support.ApiTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TaskApiTest extends ApiTestSupport {

    @Test
    void createTaskWithAllFields() throws Exception {
        JsonNode task = createTask("Preparar clase", "Revisar el material del sprint", adminId,
                "15/12/2026", "in-progress", "proposito-carrera", List.of("urgente", "backend"));

        assertThat(task.get("title").asText()).isEqualTo("Preparar clase");
        assertThat(task.get("description").asText()).isEqualTo("Revisar el material del sprint");
        assertThat(task.get("status").asText()).isEqualTo("in-progress");
        assertThat(task.get("category").asText()).isEqualTo("proposito-carrera");
        assertThat(task.get("dueDate").asText()).isEqualTo("15/12/2026");
        assertThat(task.get("assignee").get("id").asLong()).isEqualTo(adminId);
        assertThat(task.get("assignee").get("name").asText()).isEqualTo("Argie Rincon");
        assertThat(task.get("assignee").get("src").asText()).isEqualTo("avatar.svg");
        assertThat(task.get("tags").toString()).isEqualTo("[\"urgente\",\"backend\"]");
        assertThat(task.get("comments").size()).isZero();
        assertThat(task.hasNonNull("createdAt")).isTrue();
    }

    @Test
    void listTasksByStatusAndAll() throws Exception {
        createDefaultTask("in-progress");
        createDefaultTask("done");

        mvc.perform(get("/api/tasks").param("status", "in-progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("in-progress"));

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getTaskById() throws Exception {
        JsonNode task = createDefaultTask("pending");
        long id = task.get("id").asLong();

        mvc.perform(get("/api/tasks/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Tarea de prueba"));
    }

    @Test
    void updateTaskWithAllFields() throws Exception {
        JsonNode task = createDefaultTask("pending");
        long id = task.get("id").asLong();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("title", "Tarea actualizada");
        body.put("description", "Descripción actualizada del sprint");
        body.put("userId", adminId);
        body.put("status", "in-review");
        body.put("category", "vitalidad-cuerpo");
        body.put("tags", List.of("backend"));
        body.put("dueDate", "20/12/2026");

        mvc.perform(put("/api/tasks/{id}", id).contentType(MediaType.APPLICATION_JSON).content(json(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Tarea actualizada"))
                .andExpect(jsonPath("$.status").value("in-review"))
                .andExpect(jsonPath("$.category").value("vitalidad-cuerpo"))
                .andExpect(jsonPath("$.dueDate").value("20/12/2026"))
                .andExpect(jsonPath("$.tags[0]").value("backend"))
                .andExpect(jsonPath("$.assignee.id").value(adminId));
    }

    @Test
    void reassignAndUnassignTask() throws Exception {
        JsonNode task = createDefaultTask("pending");
        long id = task.get("id").asLong();

        Map<String, Object> reassign = taskPayload("Tarea de prueba", "Descripción suficientemente larga",
                secondUserId, "15/12/2026", "pending", "proposito-carrera", List.of("urgente"));

        mvc.perform(put("/api/tasks/{id}", id).contentType(MediaType.APPLICATION_JSON).content(json(reassign)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignee.id").value(secondUserId))
                .andExpect(jsonPath("$.assignee.name").value("Luis User"))
                .andExpect(jsonPath("$.assignee.src").value("luis.svg"));

        Map<String, Object> unassign = taskPayload("Tarea de prueba", "Descripción suficientemente larga",
                null, "15/12/2026", "pending", "proposito-carrera", List.of("urgente"));

        mvc.perform(put("/api/tasks/{id}", id).contentType(MediaType.APPLICATION_JSON).content(json(unassign)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignee").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void changeTaskStatus() throws Exception {
        JsonNode task = createDefaultTask("pending");
        long id = task.get("id").asLong();

        Map<String, Object> body = taskPayload("Tarea de prueba", "Descripción suficientemente larga",
                adminId, "15/12/2026", "done", "proposito-carrera", List.of("urgente"));

        mvc.perform(put("/api/tasks/{id}", id).contentType(MediaType.APPLICATION_JSON).content(json(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("done"));
    }

    @Test
    void deleteTask() throws Exception {
        JsonNode task = createDefaultTask("pending");
        long id = task.get("id").asLong();

        mvc.perform(delete("/api/tasks/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/tasks/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidTaskPayloads() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content(json(taskPayload("", "Descripción suficientemente larga", adminId,
                                null, null, null, List.of()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasItem(containsString("title"))));

        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content(json(taskPayload("Tarea válida", "corta", adminId,
                                null, null, null, List.of()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasItem(containsString("description"))));

        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content(json(taskPayload("Tarea válida", "Descripción suficientemente larga", 999L,
                                null, null, null, List.of()))))
                .andExpect(status().isNotFound());

        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content(json(taskPayload("Tarea válida", "Descripción suficientemente larga", adminId,
                                null, "no-existe", null, List.of()))))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content(json(taskPayload("Tarea válida", "Descripción suficientemente larga", adminId,
                                "2026-12-15", null, null, List.of()))))
                .andExpect(status().isBadRequest());
    }
}

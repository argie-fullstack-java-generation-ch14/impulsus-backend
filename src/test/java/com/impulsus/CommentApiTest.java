package com.impulsus;

import com.fasterxml.jackson.databind.JsonNode;
import com.impulsus.support.ApiTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CommentApiTest extends ApiTestSupport {

    @Test
    void commentLifecycle() throws Exception {
        JsonNode task = createDefaultTask("pending");
        long taskId = task.get("id").asLong();

        MvcResult created = mvc.perform(post("/api/tasks/{id}/comments", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("text", "Primer comentario"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.text").value("Primer comentario"))
                .andExpect(jsonPath("$.author.name").value("Argie Rincon"))
                .andExpect(jsonPath("$.author.src").value("avatar.svg"))
                .andReturn();

        JsonNode comment = objectMapper.readTree(created.getResponse().getContentAsString());
        String commentId = comment.get("id").asText();
        assertThat(commentId).startsWith("c-");
        assertThat(comment.get("updatedAt").isNull()).isTrue();

        mvc.perform(put("/api/tasks/{taskId}/comments/{commentId}", taskId, commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("text", "Comentario editado"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Comentario editado"))
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());

        mvc.perform(get("/api/tasks/{id}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comments.length()").value(1))
                .andExpect(jsonPath("$.comments[0].text").value("Comentario editado"));

        mvc.perform(delete("/api/tasks/{taskId}/comments/{commentId}", taskId, commentId))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/tasks/{id}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comments.length()").value(0));
    }

    @Test
    void rejectsCommentOnMissingTask() throws Exception {
        mvc.perform(post("/api/tasks/{id}/comments", 999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("text", "Comentario"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsMissingComment() throws Exception {
        JsonNode task = createDefaultTask("pending");
        long taskId = task.get("id").asLong();

        mvc.perform(put("/api/tasks/{taskId}/comments/{commentId}", taskId, "c-missing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("text", "Comentario editado"))))
                .andExpect(status().isNotFound());

        mvc.perform(delete("/api/tasks/{taskId}/comments/{commentId}", taskId, "c-missing"))
                .andExpect(status().isNotFound());
    }
}

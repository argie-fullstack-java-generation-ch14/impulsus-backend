package com.impulsus;

import com.impulsus.support.ApiTestSupport;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MetricsApiTest extends ApiTestSupport {

    @Test
    void countsTasksByStatus() throws Exception {
        createDefaultTask("pending");
        createDefaultTask("pending");
        createDefaultTask("in-progress");
        createDefaultTask("done");

        mvc.perform(get("/api/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.byStatus.pending").value(2))
                .andExpect(jsonPath("$.byStatus['in-progress']").value(1))
                .andExpect(jsonPath("$.byStatus['in-review']").value(0))
                .andExpect(jsonPath("$.byStatus.blocked").value(0))
                .andExpect(jsonPath("$.byStatus.paused").value(0))
                .andExpect(jsonPath("$.byStatus.done").value(1));
    }
}

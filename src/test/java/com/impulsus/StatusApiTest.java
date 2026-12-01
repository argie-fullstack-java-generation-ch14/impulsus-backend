package com.impulsus;

import com.impulsus.support.ApiTestSupport;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StatusApiTest extends ApiTestSupport {

    @Test
    void listsTheSixStatuses() throws Exception {
        mvc.perform(get("/api/statuses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[0].key").value("pending"))
                .andExpect(jsonPath("$[0].label").value("Pendiente"))
                .andExpect(jsonPath("$[1].key").value("in-progress"))
                .andExpect(jsonPath("$[5].key").value("done"))
                .andExpect(jsonPath("$[5].label").value("Completado"));
    }
}

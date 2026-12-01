package com.impulsus;

import com.impulsus.support.ApiTestSupport;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CategoryApiTest extends ApiTestSupport {

    @Test
    void listsTheEightCategories() throws Exception {
        mvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(8))
                .andExpect(jsonPath("$[0].key").value("habito-mentalidad"))
                .andExpect(jsonPath("$[0].label").value("Hábitos y Mentalidades"))
                .andExpect(jsonPath("$[0].icon").value("fa-solid fa-seedling"))
                .andExpect(jsonPath("$[0].description").isNotEmpty())
                .andExpect(jsonPath("$[7].key").value("accion-transitoria"));
    }
}

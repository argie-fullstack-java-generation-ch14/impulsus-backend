package com.impulsus;

import com.impulsus.support.ApiTestSupport;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserApiTest extends ApiTestSupport {

    @Test
    void listsUsersWithAvatarAndRole() throws Exception {
        mvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].name", hasItems("Argie Rincon", "Luis User")))
                .andExpect(jsonPath("$[*].src", hasItems("avatar.svg", "luis.svg")))
                .andExpect(jsonPath("$[*].role", hasItems("ADMIN", "USER")))
                .andExpect(jsonPath("$[0].id").exists());
    }
}

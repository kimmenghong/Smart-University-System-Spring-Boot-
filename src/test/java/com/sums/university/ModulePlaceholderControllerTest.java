package com.sums.university;

import com.sums.university.controller.ModulePlaceholderController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ModulePlaceholderControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ModulePlaceholderController()).build();
    }








    @Test
    @DisplayName("10. GET /fees renders placeholder view with fees context")
    void testFeesEndpoint() throws Exception {
        mockMvc.perform(get("/fees"))
                .andExpect(status().isOk())
                .andExpect(view().name("common/placeholder"))
                .andExpect(model().attribute("activeNav", "fees"));
    }

    @Test
    @DisplayName("11. GET /library renders placeholder view with library context")
    void testLibraryEndpoint() throws Exception {
        mockMvc.perform(get("/library"))
                .andExpect(status().isOk())
                .andExpect(view().name("common/placeholder"))
                .andExpect(model().attribute("activeNav", "library"));
    }
}

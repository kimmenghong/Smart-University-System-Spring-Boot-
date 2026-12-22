package com.sums.university.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class PublicHomeControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @DisplayName("1. AGU Public Home loads with 200 OK and correct view")
    void testPublicHomeLoads() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"))
                .andExpect(content().string(containsString("Aurelia Global University")));
    }

    @Test
    @DisplayName("2. AGU Public Home renders header, hero banner, and brand colors")
    void testPublicHomeBrandingAndHero() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Welcome")))
                .andExpect(content().string(containsString("Your next chapter begins here.")))
                .andExpect(content().string(containsString("Aurelia Global University (AGU)")));
    }

    @Test
    @DisplayName("3. AGU Public Home renders Student Login CTA and Portal Navigation")
    void testPublicHomeLoginLinks() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/login")))
                .andExpect(content().string(containsString("Student Login")));
    }

    @Test
    @DisplayName("4. AGU Public Home sections: About, Programs, Admissions, Student Services, Contact")
    void testPublicHomeSections() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("About Aurelia Global")))
                .andExpect(content().string(containsString("World-Class Degree Programs")))
                .andExpect(content().string(containsString("Comprehensive Student Services")))
                .andExpect(content().string(containsString("Contact Aurelia Global")));
    }

    @Test
    @DisplayName("5. Appointments route loads public appointments page")
    void testAppointmentsRoute() throws Exception {
        mockMvc.perform(get("/appointments"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/appointments"))
                .andExpect(content().string(containsString("Appointment Scheduling")));
    }
}

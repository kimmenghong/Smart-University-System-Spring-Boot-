package com.sums.university;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
class OpenApiDocumentationTest {
    @Autowired WebApplicationContext context;
    @Autowired RequestMappingHandlerMapping requestMappingHandlerMapping;

    @Test
    void documentsEveryControllerMappingWithoutRemovingWriteProtection() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        String json = mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        var paths = new ObjectMapper().readTree(json).path("paths");
        requestMappingHandlerMapping.getHandlerMethods().forEach((mapping, handler) -> {
            if (handler.getBeanType().getPackageName().equals("com.sums.university.controller")) {
                for (String path : mapping.getPatternValues()) {
                    assertTrue(paths.has(path), "Undocumented path: " + path);
                    for (var method : mapping.getMethodsCondition().getMethods()) {
                        assertTrue(paths.path(path).has(method.name().toLowerCase()), "Undocumented method: " + method + " " + path);
                    }
                }
            }
        });
        mvc.perform(post("/admin/users")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("docs-test").roles("ADMIN"))
                .header("Accept", "application/json"))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/login?expired=true"))
                .andExpect(result -> org.junit.jupiter.api.Assertions.assertNull(result.getHandler(), "CSRF failure must stop before the controller"));
        mvc.perform(get("/admin/users").header("Accept", "application/json")).andExpect(status().isUnauthorized());
    }
}

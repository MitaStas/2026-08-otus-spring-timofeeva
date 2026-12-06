package ru.otus.hw.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.flyway.locations=classpath:db/migration/schema,classpath:db/migration/data",
        "spring.datasource.url=jdbc:h2:mem:securitytest;DB_CLOSE_DELAY=-1"
})
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @ValueSource(strings = {"/", "/books", "/authors", "/genres", "/api/books", "/api/books/1",
            "/api/authors", "/api/authors/1", "/api/genres", "/api/genres/1", "/api/books/1/comments",
            "/styles.css", "/books.js"})
    void shouldRedirectAnonymousRequestsToLogin(String url) throws Exception {
        mockMvc.perform(get(url))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void shouldAllowLoginPage() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void shouldAuthenticateUserFromDatabase() throws Exception {
        var result = mockMvc.perform(formLogin().user("user").password("password"))
                .andExpect(authenticated().withUsername("user"))
                .andReturn();
        var session = (MockHttpSession) result.getRequest().getSession(false);
        mockMvc.perform(get("/api/books").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/").session(session)).andExpect(status().isOk());
        mockMvc.perform(post("/api/authors").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectInvalidCredentials() throws Exception {
        mockMvc.perform(formLogin().user("user").password("wrong"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
        mockMvc.perform(formLogin().user("unknown").password("password"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void shouldProtectMutatingEndpointsFromAnonymousUsers() throws Exception {
        mockMvc.perform(post("/api/books").with(csrf())).andExpect(status().is3xxRedirection());
        mockMvc.perform(put("/api/books/1").with(csrf())).andExpect(status().is3xxRedirection());
        mockMvc.perform(delete("/api/books/1").with(csrf())).andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/api/authors").with(csrf())).andExpect(status().is3xxRedirection());
        mockMvc.perform(put("/api/authors/1").with(csrf())).andExpect(status().is3xxRedirection());
        mockMvc.perform(delete("/api/authors/1").with(csrf())).andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/api/genres").with(csrf())).andExpect(status().is3xxRedirection());
        mockMvc.perform(put("/api/genres/1").with(csrf())).andExpect(status().is3xxRedirection());
        mockMvc.perform(delete("/api/genres/1").with(csrf())).andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/api/books/1/comments").with(csrf())).andExpect(status().is3xxRedirection());
        mockMvc.perform(delete("/api/books/1/comments/1").with(csrf())).andExpect(status().is3xxRedirection());
    }
}

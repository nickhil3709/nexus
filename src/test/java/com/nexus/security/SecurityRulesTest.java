package com.nexus.security;

import com.nexus.user.Role;
import com.nexus.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityRulesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TokenService tokenService;

    private String bearer(Role role) {
        return "Bearer " + tokenService.createToken(new User("test", "unused", role));
    }

    @Test
    void listWithoutTokenIs401() throws Exception {
        mockMvc.perform(get("/api/v1/transactions").header("Origin", "http://localhost:4200"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    @Test
    void viewerCannotRetry() throws Exception {
        mockMvc.perform(post("/api/v1/transactions/0/retry").header("Authorization", bearer(Role.VIEWER)))
                .andExpect(status().isForbidden());
    }


    @Test
    void viewerCanReadTheList() throws Exception{
        mockMvc.perform(get("/api/v1/transactions").header("Authorization", bearer(Role.VIEWER)))
                .andExpect(status().isOk());
    }

    @Test
    void operatorCanRetry() throws Exception{
        mockMvc.perform(post("/api/v1/transactions/0/retry").header("Authorization", bearer(Role.OPERATOR)))
                .andExpect(status().isNotFound());
    }
}
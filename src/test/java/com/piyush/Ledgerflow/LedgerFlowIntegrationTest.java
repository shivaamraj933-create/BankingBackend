package com.piyush.Ledgerflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.piyush.Ledgerflow.dto.request.LoginRequest;
import com.piyush.Ledgerflow.dto.request.RegisterRequest;
import com.piyush.Ledgerflow.dto.request.TransferRequest;
import com.piyush.Ledgerflow.dto.request.response.AuthResponse;
import com.piyush.Ledgerflow.dto.request.response.CreateAccountResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LedgerFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testFullUserFlow() throws Exception {
        // 1. Register User A
        RegisterRequest registerUserA = new RegisterRequest();
        registerUserA.setName("Alice");
        registerUserA.setEmail("alice@example.com");
        registerUserA.setPassword("Password123!");

        MvcResult regResultA = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerUserA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();

        AuthResponse authUserA = objectMapper.readValue(regResultA.getResponse().getContentAsString(), AuthResponse.class);

        // 2. Create Account for User A
        MvcResult accResultA = mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer " + authUserA.getToken()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountId").exists())
                .andReturn();

        CreateAccountResponse accountA = objectMapper.readValue(accResultA.getResponse().getContentAsString(), CreateAccountResponse.class);

        // 3. Login as System User & Fund Account A
        LoginRequest systemLogin = new LoginRequest();
        systemLogin.setEmail("system@ledgerflow.com");
        systemLogin.setPassword("SystemPassword123!");

        MvcResult sysLoginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(systemLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();

        AuthResponse authSystem = objectMapper.readValue(sysLoginResult.getResponse().getContentAsString(), AuthResponse.class);

        TransferRequest initialFundRequest = new TransferRequest();
        initialFundRequest.setToAccountId(accountA.getAccountId());
        initialFundRequest.setAmount(new BigDecimal("1000.00"));
        initialFundRequest.setIdempotencyKey("init-fund-1");

        mockMvc.perform(post("/api/transactions/system/initial-funds")
                        .header("Authorization", "Bearer " + authSystem.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(initialFundRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // 4. Verify Account A Balance is 1000.00
        mockMvc.perform(get("/api/accounts/balance/" + accountA.getAccountId())
                        .header("Authorization", "Bearer " + authUserA.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1000.00));
    }
}

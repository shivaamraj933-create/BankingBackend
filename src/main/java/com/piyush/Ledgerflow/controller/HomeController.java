package com.piyush.Ledgerflow.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> home() {
        return ResponseEntity.ok(Map.of(
                "application", "LedgerFlow API",
                "status", "UP",
                "message", "LedgerFlow Backend API is running successfully.",
                // "h2Console", "/h2-console",
                "endpoints", Map.of(
                        "register", "POST /api/auth/register",
                        "login", "POST /api/auth/login",
                        "logout", "POST /api/auth/logout",
                        "createAccount", "POST /api/accounts (requires Bearer token)",
                        "getAccounts", "GET /api/accounts (requires Bearer token)",
                        "getBalance", "GET /api/accounts/balance/{id} (requires Bearer token)",
                        "transfer", "POST /api/transactions (requires Bearer token)",
                        "initialFunds", "POST /api/transactions/system/initial-funds (requires ROLE_SYSTEM)"
                )
        ));
    }
}

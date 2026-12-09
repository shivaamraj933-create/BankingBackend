package com.piyush.Ledgerflow.config;

import com.piyush.Ledgerflow.entity.Account;
import com.piyush.Ledgerflow.entity.User;
import com.piyush.Ledgerflow.enums.AccountStatus;
import com.piyush.Ledgerflow.repository.AccountRepository;
import com.piyush.Ledgerflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String systemEmail = "system@ledgerflow.com";
        User systemUser = userRepository.findByEmail(systemEmail)
                .orElseGet(() -> {
                    User user = User.builder()
                            .name("System Admin")
                            .email(systemEmail)
                            .password(passwordEncoder.encode("SystemPassword123!"))
                            .systemUser(true)
                            .build();
                    log.info("Seeding system user with email {}", systemEmail);
                    return userRepository.save(user);
                });

        if (accountRepository.findByUser(systemUser).isEmpty()) {
            Account systemAccount = Account.builder()
                    .user(systemUser)
                    .currency("INR")
                    .status(AccountStatus.ACTIVE)
                    .build();
            accountRepository.save(systemAccount);
            log.info("Seeding system account for system user");
        }
    }
}

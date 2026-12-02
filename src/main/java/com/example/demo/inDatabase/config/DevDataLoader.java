package com.example.demo.inDatabase.config;

import com.example.demo.inDatabase.model.Account;
import com.example.demo.inDatabase.model.User;
import com.example.demo.inDatabase.repository.AccountRepository;
import com.example.demo.inDatabase.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Component
@Profile("!test")
public class DevDataLoader implements CommandLineRunner {

    static final UUID USER_1 = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001");
    static final UUID USER_2 = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000002");
    static final UUID ACCOUNT_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    static final UUID ACCOUNT_2 = UUID.fromString("22222222-2222-2222-2222-222222222222");

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public DevDataLoader(UserRepository userRepository,
                         AccountRepository accountRepository,
                         PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        User user1 = ensureUser(USER_1, "user1@example.com", "password1");
        User user2 = ensureUser(USER_2, "user2@example.com", "password2");
        createAdmin("admin@email.com");

        ensureAccount(ACCOUNT_1, new BigDecimal("100.00"), user1);
        ensureAccount(ACCOUNT_2, new BigDecimal("100.00"), user2);

        log.info("Sample data ready: user1@example.com -> account {}, user2@example.com -> account {}",
                ACCOUNT_1, ACCOUNT_2);
    }

    private User ensureUser(UUID id, String email, String rawPassword) {
        return userRepository.findByEmail(email)
                .orElseGet(() -> userRepository.save(new User(id, email, passwordEncoder.encode(rawPassword), "USER")));
    }

    private User createAdmin(String email) {
        return userRepository.findByEmail(email)
                .orElseGet(() -> new User(UUID.randomUUID(), email, passwordEncoder.encode("password"), "ADMIN"));

    }

    private void ensureAccount(UUID id, BigDecimal balance, User owner) {
        if (!accountRepository.existsById(id)) {
            accountRepository.save(new Account(id, balance, owner));
        }
    }
}

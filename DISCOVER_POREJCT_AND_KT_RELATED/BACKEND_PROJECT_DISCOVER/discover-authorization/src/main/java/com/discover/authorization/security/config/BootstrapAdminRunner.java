package com.discover.authorization.security.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.discover.authorization.security.entity.AppUser;
import com.discover.authorization.security.entity.UserRole;
import com.discover.authorization.security.repository.AppUserRepository;

/**
 * Local-development bootstrap only.
 * Disable this feature in production with BOOTSTRAP_ADMIN_ENABLED=false.
 */
@Component
public class BootstrapAdminRunner implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(BootstrapAdminRunner.class);

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.bootstrap-admin.enabled:false}")
    private boolean enabled;

    @Value("${app.security.bootstrap-admin.username:admin}")
    private String username;

    @Value("${app.security.bootstrap-admin.email:admin@discover.local}")
    private String email;

    @Value("${app.security.bootstrap-admin.password:}")
    private String password;

    public BootstrapAdminRunner(AppUserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!enabled) {
            return;
        }

        if (password == null || password.length() < 10) {
            logger.warn("Bootstrap admin was enabled but no password of at least 10 characters was configured. No admin was created.");
            return;
        }

        if (repository.existsByUsername(username) || repository.existsByEmail(email)) {
            logger.info("Bootstrap admin already exists; no account was changed.");
            return;
        }

        AppUser admin = new AppUser();
        admin.setUsername(username);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(UserRole.ADMIN);
        admin.setEnabled(true);
        repository.save(admin);

        logger.warn("A local bootstrap ADMIN account was created. Disable bootstrap admin after initial setup.");
    }
}

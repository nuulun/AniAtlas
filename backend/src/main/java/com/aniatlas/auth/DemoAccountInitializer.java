package com.aniatlas.auth;

import com.aniatlas.catalogue.GenreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;

@Component
@Profile("!test")
public class DemoAccountInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoAccountInitializer.class);

    private final AppUserRepository userRepository;
    private final GenreRepository genreRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoAccountInitializer(
            AppUserRepository userRepository,
            GenreRepository genreRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.genreRepository = genreRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensureUser("moderator@aniatlas.local", "moderator", Role.MODERATOR, List.of("horror", "sci-fi", "surreal"));
        ensureUser("author@aniatlas.local", "indie_creator", Role.AUTHOR, List.of("comedy", "fantasy", "action"));
        ensureUser("viewer@aniatlas.local", "demo_viewer", Role.USER, List.of("horror", "comedy", "surreal"));
    }

    private void ensureUser(String email, String username, Role role, List<String> genreSlugs) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        AppUser u = new AppUser();
        u.setEmail(email);
        u.setUsername(username);
        u.setPasswordHash(passwordEncoder.encode("password123"));
        u.setRole(role);
        u.setPreferredGenres(new LinkedHashSet<>(genreRepository.findBySlugIn(genreSlugs)));
        userRepository.save(u);
        log.info("Seeded local demo account: {} ({})", email, role);
    }
}

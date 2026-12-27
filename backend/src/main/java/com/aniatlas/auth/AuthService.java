package com.aniatlas.auth;

import com.aniatlas.auth.AuthDtos.*;
import com.aniatlas.catalogue.CatalogueDtos.GenreDto;
import com.aniatlas.catalogue.Genre;
import com.aniatlas.catalogue.GenreRepository;
import com.aniatlas.common.ApiException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final GenreRepository genreRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            AppUserRepository userRepository,
            GenreRepository genreRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.genreRepository = genreRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        String username = req.username().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Email is already registered");
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw ApiException.conflict("Username is already taken");
        }

        List<Genre> genres = resolveMinimumGenres(req.favouriteGenreSlugs());

        AppUser user = new AppUser();
        user.setEmail(email);
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(req.isAuthor() ? Role.AUTHOR : Role.USER);
        user.setPreferredGenres(new LinkedHashSet<>(genres));

        AppUser saved = userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(saved), toProfileDto(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        AppUser user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password"));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw ApiException.unauthorized("Invalid email or password");
        }
        AppUser hydrated = userRepository.findWithGenresById(user.getId()).orElse(user);
        return new AuthResponse(jwtService.generateToken(hydrated), toProfileDto(hydrated));
    }

    @Transactional(readOnly = true)
    public UserProfileDto getProfile(Long userId) {
        AppUser user = userRepository.findWithGenresById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found"));
        return toProfileDto(user);
    }

    @Transactional
    public AuthResponse updatePreferences(Long userId, UpdatePreferencesRequest req) {
        AppUser user = userRepository.findWithGenresById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found"));
        List<Genre> genres = resolveMinimumGenres(req.favouriteGenreSlugs());
        user.setPreferredGenres(new LinkedHashSet<>(genres));
        if (req.isAuthor() != null && user.getRole() != Role.MODERATOR) {
            user.setRole(req.isAuthor() ? Role.AUTHOR : Role.USER);
        }
        AppUser saved = userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(saved), toProfileDto(saved));
    }

    private List<Genre> resolveMinimumGenres(List<String> slugs) {
        List<String> uniqueSlugs = slugs.stream()
                .map(s -> s.trim().toLowerCase(Locale.ROOT))
                .distinct()
                .toList();
        List<Genre> genres = genreRepository.findBySlugIn(uniqueSlugs);
        if (genres.size() < 3) {
            throw ApiException.badRequest("Please select at least 3 valid favourite genres");
        }
        return genres;
    }

    private UserProfileDto toProfileDto(AppUser user) {
        List<GenreDto> genres = user.getPreferredGenres().stream()
                .map(GenreDto::from)
                .sorted(Comparator.comparing(GenreDto::name))
                .toList();
        return new UserProfileDto(user.getId(), user.getEmail(), user.getUsername(), user.getRole(), genres);
    }
}

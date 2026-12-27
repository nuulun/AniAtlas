package com.aniatlas.auth;

import com.aniatlas.catalogue.CatalogueDtos.GenreDto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class AuthDtos {

    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Email @Size(max = 255) String email,
            @NotBlank @Size(min = 3, max = 64) String username,
            @NotBlank @Size(min = 8, max = 128) String password,
            boolean isAuthor,
            @NotEmpty @Size(min = 3, message = "Choose at least 3 favourite genres") List<String> favouriteGenreSlugs
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record UpdatePreferencesRequest(
            @NotEmpty @Size(min = 3, message = "Choose at least 3 favourite genres") List<String> favouriteGenreSlugs,
            Boolean isAuthor
    ) {}

    public record UserProfileDto(
            Long id,
            String email,
            String username,
            Role role,
            List<GenreDto> preferredGenres
    ) {}

    public record AuthResponse(
            String token,
            UserProfileDto user
    ) {}
}

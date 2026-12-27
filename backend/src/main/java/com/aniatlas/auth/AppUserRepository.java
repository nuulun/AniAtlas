package com.aniatlas.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByUsernameIgnoreCase(String username);

    @Query("SELECT u FROM AppUser u LEFT JOIN FETCH u.preferredGenres WHERE u.id = :id")
    Optional<AppUser> findWithGenresById(@Param("id") Long id);
}

package com.althaf.solvit.user.repository;
import com.althaf.solvit.user.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.*;
public interface UserProfileRepository extends JpaRepository<UserProfile, String> {
    Optional<UserProfile> findByKeycloakId(String keycloakId);
    Optional<UserProfile> findByEmail(String email);
    List<UserProfile> findByProfileTypeAndCityAndAvailableTrue(ProfileType type, String city);

    @Query("SELECT u FROM UserProfile u JOIN SolverSkill s ON s.solver.id = u.id WHERE s.category = :category AND u.city = :city AND u.available = true ORDER BY u.averageRating DESC")
    List<UserProfile> findAvailableSolversBySkillAndCity(String category, String city);
}

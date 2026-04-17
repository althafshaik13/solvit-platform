package com.althaf.solvit.auth.repository;
import com.althaf.solvit.auth.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface UserAccountRepository extends JpaRepository<UserAccount, String> {
    Optional<UserAccount> findByKeycloakId(String keycloakId);
    List<UserAccount> findByRole(UserRole role);
}

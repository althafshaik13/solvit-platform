package com.althaf.solvit.user.service;

import com.althaf.solvit.user.dto.*;
import com.althaf.solvit.user.entity.*;
import com.althaf.solvit.user.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service @Slf4j @RequiredArgsConstructor
public class UserProfileService {

    private final UserProfileRepository profileRepository;

    @Transactional
    public ProfileResponse createProfile(CreateProfileRequest req) {
        if (profileRepository.findByEmail(req.getEmail()).isPresent())
            throw new RuntimeException("Profile already exists for: " + req.getEmail());

        UserProfile profile = UserProfile.builder()
            .keycloakId(req.getKeycloakId()).name(req.getName())
            .email(req.getEmail()).phone(req.getPhone())
            .city(req.getCity()).state(req.getState())
            .profileType(req.getProfileType()).build();

        return toResponse(profileRepository.save(profile));
    }

    public ProfileResponse getProfile(String id) {
        return toResponse(profileRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Profile not found: " + id)));
    }

    public List<ProfileResponse> findSolvers(String category, String city) {
        return profileRepository.findAvailableSolversBySkillAndCity(category, city)
            .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ProfileResponse updateRating(String solverId, double newRating) {
        UserProfile solver = profileRepository.findById(solverId)
            .orElseThrow(() -> new RuntimeException("Solver not found"));
        int total = solver.getTotalRatings() == null ? 0 : solver.getTotalRatings();
        double avg = solver.getAverageRating() == null ? 0 : solver.getAverageRating();
        solver.setTotalRatings(total + 1);
        solver.setAverageRating(((avg * total) + newRating) / (total + 1));
        return toResponse(profileRepository.save(solver));
    }

    private ProfileResponse toResponse(UserProfile p) {
        return ProfileResponse.builder().id(p.getId()).name(p.getName())
            .email(p.getEmail()).phone(p.getPhone()).city(p.getCity())
            .state(p.getState()).profileType(p.getProfileType())
            .averageRating(p.getAverageRating()).available(p.isAvailable()).build();
    }
}

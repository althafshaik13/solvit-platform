package com.althaf.solvit.user.controller;

import com.althaf.solvit.user.dto.*;
import com.althaf.solvit.user.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/users") @RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService profileService;

    @PostMapping
    public ResponseEntity<ProfileResponse> create(@Valid @RequestBody CreateProfileRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.createProfile(req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfileResponse> get(@PathVariable String id) {
        return ResponseEntity.ok(profileService.getProfile(id));
    }

    @GetMapping("/solvers")
    public ResponseEntity<List<ProfileResponse>> findSolvers(
            @RequestParam String category, @RequestParam String city) {
        return ResponseEntity.ok(profileService.findSolvers(category, city));
    }

    @PatchMapping("/{id}/rating")
    public ResponseEntity<ProfileResponse> updateRating(@PathVariable String id, @RequestParam double rating) {
        return ResponseEntity.ok(profileService.updateRating(id, rating));
    }
}

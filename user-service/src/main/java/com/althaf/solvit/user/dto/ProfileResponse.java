package com.althaf.solvit.user.dto;
import com.althaf.solvit.user.entity.ProfileType;
import lombok.Builder; import lombok.Data;
@Data @Builder
public class ProfileResponse {
    private String id, name, email, phone, city, state;
    private ProfileType profileType;
    private Double averageRating;
    private boolean available;
}

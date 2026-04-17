package com.althaf.solvit.user.dto;
import com.althaf.solvit.user.entity.ProfileType;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class CreateProfileRequest {
    @NotBlank private String keycloakId;
    @NotBlank private String name;
    @NotBlank @Email private String email;
    private String phone;
    private String city;
    private String state;
    @NotNull private ProfileType profileType;
}

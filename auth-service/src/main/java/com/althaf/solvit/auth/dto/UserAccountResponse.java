package com.althaf.solvit.auth.dto;
import com.althaf.solvit.auth.entity.UserRole;
import lombok.Builder; import lombok.Data;
@Data @Builder
public class UserAccountResponse { private String id, email; private UserRole role; private boolean active; }

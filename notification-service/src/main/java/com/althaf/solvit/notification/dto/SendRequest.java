package com.althaf.solvit.notification.dto;
import com.althaf.solvit.notification.enums.Channel;
import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull;
import lombok.Data;
@Data
public class SendRequest {
    @NotBlank private String recipient;
    @NotNull private Channel channel;
    @NotBlank private String subject;
    @NotBlank private String body;
    private String referenceId;
}

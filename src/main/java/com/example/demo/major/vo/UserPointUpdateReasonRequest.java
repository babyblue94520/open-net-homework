package com.example.demo.major.vo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserPointUpdateReasonRequest {
    @NotBlank(message = "reason is required")
    private String reason;
}

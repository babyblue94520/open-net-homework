package com.example.demo.major.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserPointPlusRequest {
    @NotBlank(message = "userId is required")
    private String userId;

    @NotNull(message = "amount is required")
    private Long amount;

    private String reason;
}

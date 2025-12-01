package com.example.ExpenseService.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UpdateExpenseDto {
    @NotNull
    private Long id;

    @NotNull
    private Long version;

    @NotNull
    @DecimalMin(value = "0.01", inclusive = true)
    private BigDecimal amount;

    private String currency;

    private Long categoryId;
}



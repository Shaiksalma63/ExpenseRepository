package com.example.ExpenseService.dto;
import lombok.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder

public class CreateExpenseDto {
	   @NotNull
	    private Long employeeId;

	    @NotNull
	    @DecimalMin(value = "0.01", inclusive = true)
	    private BigDecimal amount;

	    private String currency;

	    private Long categoryId;

}

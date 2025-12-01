package com.example.ExpenseService.dto;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder

public class DuplicateCheckRequest {
	 private Long employeeId;
	    private BigDecimal amount;
	    private Instant date;
	    private Long categoryId;
	}



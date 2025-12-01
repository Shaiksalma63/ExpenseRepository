package com.example.ExpenseService.dto;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder

public class ExpenseDto {
	 private Long id;
	    private String claimNumber;
	    private Long employeeId;
	    private BigDecimal amount;
	    private String currency;
	    private Long categoryId;
	    private Instant submittedAt;
	    private String status;
	    private Long currentApproverId;
	    private List<ReceiptDto> receipts;
	    private String duplicateHash;
	    private Long version;
	    private Instant createdAt;
	    private Instant updatedAt;
	    private Instant paidAt;
	    private String payoutReference;

}

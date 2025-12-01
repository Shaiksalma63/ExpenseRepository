package com.example.ExpenseService.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "expense_categories")

public class ExpenseCategory {
	  @Id
	    @GeneratedValue(strategy = GenerationType.UUID)
	    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "CHAR(36)")
	    private UUID id;

	    private String name;

	    @Column(name = "max_limit", precision = 19, scale = 2)
	    private BigDecimal maxLimit;

	    @Column(name = "require_receipt_above", precision = 19, scale = 2)
	    private BigDecimal requireReceiptAbove;

}

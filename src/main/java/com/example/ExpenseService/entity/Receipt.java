package com.example.ExpenseService.entity;
import jakarta.persistence.*;
import lombok.*;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "receipts")

public class Receipt {
	 @Id
	    @GeneratedValue(strategy = GenerationType.UUID)
	    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "CHAR(36)")
	    private Long id;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "expense_claim_id")
	    private ExpenseClaim expenseClaim;

	    private String filename;
	    private String url;
	    private String mimeType;
	    private Long size;

}

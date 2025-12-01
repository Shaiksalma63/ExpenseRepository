package com.example.ExpenseService.entity;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "expense_claims", indexes = {@Index(columnList = "claim_number", name = "idx_claim_number", unique = true)})

public class ExpenseClaim {
	 @Id
	    @GeneratedValue(strategy = GenerationType.UUID)
	    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "CHAR(36)")
	    private Long id;

	    @Column(name = "claim_number", nullable = false, unique = true)
	    private String claimNumber;

	    @Column(name = "employee_id", nullable = false, columnDefinition = "CHAR(36)")
	    private Long employeeId;

	    @Column(nullable = false, precision = 19, scale = 2)
	    private BigDecimal amount;

	    private String currency;

	    @Column(name = "category_id", columnDefinition = "CHAR(36)")
	    private Long categoryId;

	    private Instant submittedAt;

	    @Enumerated(EnumType.STRING)
	    private ExpenseStatus status;

	    @Column(name = "current_approver_id", columnDefinition = "CHAR(36)")
	    private Long currentApproverId;

	    @OneToMany(mappedBy = "expenseClaim", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	    private List<Receipt> receipts;

	    @Column(name = "duplicate_hash", length = 128)
	    private String duplicateHash;

	    @Version
	    private Long version;

	    private Instant createdAt;
	    private Instant updatedAt;

	    private Instant paidAt;
	    private String payoutReference;

	    @PrePersist
	    public void prePersist() {
	        this.createdAt = Instant.now();
	        this.updatedAt = this.createdAt;
	        if (this.status == null) this.status = ExpenseStatus.DRAFT;
	    }

	    @PreUpdate
	    public void preUpdate() {
	        this.updatedAt = Instant.now();
	    }


}

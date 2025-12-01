package com.example.ExpenseService.repo;
import com.example.expenseservice.entity.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReceiptRepository extends JpaRepository<Receipt, Long> {
    List<Receipt> findByExpenseClaimId(Long expenseClaimId);
 {

}

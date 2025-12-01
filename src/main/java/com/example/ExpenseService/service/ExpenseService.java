package com.example.ExpenseService.service;
import com.example.expenseservice.dto.*;
import java.util.List;

public interface ExpenseService {
	 ExpenseDto createExpense(CreateExpenseDto dto);
	    ExpenseDto updateExpense(UpdateExpenseDto dto);
	    ExpenseDto getExpense(UUID id);
	    List<ExpenseDto> listExpenses(UUID employeeId, String status);
	    ReceiptDto uploadReceipt(UUID expenseId, java.nio.file.Path localFile, String filename, String mimeType, long size);
	    boolean duplicateCheck(DuplicateCheckRequest req);
	    List<ExpenseDto> duplicateSearch(DuplicateCheckRequest req);
	    void submitExpense(UUID id, UUID submitterId);
	    void markApproved(UUID id, UUID approverId);
	    void markRejected(UUID id, UUID approverId, String reason);
	    void finalizeAndCreatePayout(UUID id, String payoutReference);
}

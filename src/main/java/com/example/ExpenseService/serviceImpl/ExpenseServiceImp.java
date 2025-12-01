package com.example.ExpenseService.serviceImpl;
import com.example.expenseservice.dto.*;
import com.example.expenseservice.entity.*;
import com.example.expenseservice.exception.ResourceNotFoundException;
import com.example.expenseservice.repository.*;
import com.example.expenseservice.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImp {
	 private final ExpenseClaimRepository expenseRepo;
	    private final ExpenseCategoryRepository categoryRepo;
	    private final ReceiptRepository receiptRepo;
	    private final ModelMapper mapper;
	    private final EntityManager em;

	    @Override
	    @Transactional
	    public ExpenseDto createExpense(CreateExpenseDto dto) {
	        ExpenseClaim e = ExpenseClaim.builder()
	                .claimNumber(generateClaimNumber())
	                .employeeId(dto.getEmployeeId())
	                .amount(dto.getAmount())
	                .currency(dto.getCurrency())
	                .categoryId(dto.getCategoryId())
	                .status(ExpenseStatus.DRAFT)
	                .build();
	        ExpenseClaim saved = expenseRepo.save(e);
	        return toDto(saved);
	    }

	    @Override
	    @Transactional
	    public ExpenseDto updateExpense(UpdateExpenseDto dto) {
	        ExpenseClaim e = expenseRepo.findById(dto.getId()).orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
	        if (!Objects.equals(e.getVersion(), dto.getVersion())) {
	            throw new IllegalStateException("Version mismatch");
	        }
	        e.setAmount(dto.getAmount());
	        e.setCurrency(dto.getCurrency());
	        e.setCategoryId(dto.getCategoryId());
	        ExpenseClaim saved = expenseRepo.save(e);
	        return toDto(saved);
	    }

	    @Override
	    public ExpenseDto getExpense(UUID id) {
	        ExpenseClaim e = expenseRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
	        return toDto(e);
	    }

	    @Override
	    public List<ExpenseDto> listExpenses(UUID employeeId, String status) {
	        List<ExpenseClaim> list;
	        if (employeeId != null && status != null) {
	            list = expenseRepo.findByEmployeeIdAndStatus(employeeId, ExpenseStatus.valueOf(status));
	        } else if (employeeId != null) {
	            list = expenseRepo.findByEmployeeId(employeeId);
	        } else {
	            list = expenseRepo.findAll();
	        }
	        return list.stream().map(this::toDto).collect(Collectors.toList());
	    }

	    @Override
	    @Transactional
	    public ReceiptDto uploadReceipt(UUID expenseId, Path localFile, String filename, String mimeType, long size) {
	        ExpenseClaim expense = expenseRepo.findById(expenseId).orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
	        try {
	            Path storageDir = Path.of(System.getProperty("user.home"), "expense-storage");
	            Files.createDirectories(storageDir);
	            Path target = storageDir.resolve(UUID.randomUUID().toString() + "_" + filename);
	            Files.copy(localFile, target, StandardCopyOption.REPLACE_EXISTING);
	            String url = target.toUri().toString();
	            Receipt r = Receipt.builder()
	                    .expenseClaim(expense)
	                    .filename(filename)
	                    .url(url)
	                    .mimeType(mimeType)
	                    .size(size)
	                    .build();
	            receiptRepo.save(r);
	            List<Receipt> receipts = expense.getReceipts();
	            if (receipts == null) receipts = new ArrayList<>();
	            receipts.add(r);
	            expense.setReceipts(receipts);
	            expenseRepo.save(expense);
	            return mapper.map(r, ReceiptDto.class);
	        } catch (Exception ex) {
	            throw new RuntimeException("Failed to store file", ex);
	        }
	    }

	    private String generateClaimNumber() {
	        return "CLM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
	    }

	    private String computeDuplicateHash(UUID employeeId, BigDecimal amount, Instant date, UUID categoryId) {
	        try {
	            MessageDigest md = MessageDigest.getInstance("SHA-256");
	            String input = employeeId + "|" + amount + "|" + (date==null?"":date.toString()) + "|" + categoryId;
	            byte[] digest = md.digest(input.getBytes());
	            StringBuilder sb = new StringBuilder();
	            for (byte b : digest) sb.append(String.format("%02x", b));
	            return sb.toString();
	        } catch (Exception ex) {
	            throw new RuntimeException(ex);
	        }
	    }

	    @Override
	    @Transactional
	    public boolean duplicateCheck(DuplicateCheckRequest req) {
	        String dh = computeDuplicateHash(req.getEmployeeId(), req.getAmount(), req.getDate(), req.getCategoryId());
	        return expenseRepo.existsByDuplicateHashAndStatusNot(dh, ExpenseStatus.REJECTED);
	    }

	    @Override
	    @Transactional
	    public List<ExpenseDto> duplicateSearch(DuplicateCheckRequest req) {
	        String dh = computeDuplicateHash(req.getEmployeeId(), req.getAmount(), req.getDate(), req.getCategoryId());
	        List<ExpenseClaim> list = expenseRepo.findAll().stream().filter(e -> dh.equals(e.getDuplicateHash())).collect(Collectors.toList());
	        return list.stream().map(this::toDto).collect(Collectors.toList());
	    }

	    @Override
	    @Transactional
	    public void submitExpense(UUID id, UUID submitterId) {
	        ExpenseClaim e = expenseRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
	        if (e.getAmount().compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Amount must be > 0");
	        ExpenseCategory cat = null;
	        if (e.getCategoryId() != null) {
	            cat = categoryRepo.findById(e.getCategoryId()).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
	            if (cat.getMaxLimit() != null && e.getAmount().compareTo(cat.getMaxLimit()) > 0) {
	                throw new IllegalArgumentException("Amount exceeds category max limit");
	            }
	            if (cat.getRequireReceiptAbove() != null && e.getAmount().compareTo(cat.getRequireReceiptAbove()) > 0) {
	                if (e.getReceipts() == null || e.getReceipts().isEmpty()) throw new IllegalArgumentException("Receipt required for this amount");
	            }
	        }
	        String dh = computeDuplicateHash(e.getEmployeeId(), e.getAmount(), e.getCreatedAt(), e.getCategoryId());
	        if (expenseRepo.existsByDuplicateHashAndStatusNot(dh, ExpenseStatus.REJECTED)) {
	            throw new IllegalStateException("Duplicate expense found");
	        }
	        e.setDuplicateHash(dh);
	        e.setStatus(ExpenseStatus.SUBMITTED);
	        e.setSubmittedAt(Instant.now());
	        expenseRepo.save(e);
	        // publish approval event (stub)
	    }

	    @Override
	    @Transactional
	    public void markApproved(UUID id, UUID approverId) {
	        ExpenseClaim e = expenseRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
	        e.setStatus(ExpenseStatus.APPROVED);
	        expenseRepo.save(e);
	    }

	    @Override
	    @Transactional
	    public void markRejected(UUID id, UUID approverId, String reason) {
	        ExpenseClaim e = expenseRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
	        e.setStatus(ExpenseStatus.REJECTED);
	        expenseRepo.save(e);
	    }

	    @Override
	    @Transactional
	    public void finalizeAndCreatePayout(UUID id, String payoutReference) {
	        ExpenseClaim e = em.find(ExpenseClaim.class, id, LockModeType.PESSIMISTIC_WRITE);
	        if (e == null) throw new ResourceNotFoundException("Expense not found");
	        if (e.getStatus() == ExpenseStatus.PAID) throw new IllegalStateException("Already paid");
	        e.setStatus(ExpenseStatus.PAID);
	        e.setPaidAt(Instant.now());
	        e.setPayoutReference(payoutReference);
	        expenseRepo.save(e);
	    }

	    private ExpenseDto toDto(ExpenseClaim e) {
	        ExpenseDto dto = mapper.map(e, ExpenseDto.class);
	        if (e.getReceipts() != null) {
	            dto.setReceipts(e.getReceipts().stream().map(r -> mapper.map(r, ReceiptDto.class)).collect(Collectors.toList()));
	        }
	        dto.setStatus(e.getStatus().name());
	        return dto;
	    }

}

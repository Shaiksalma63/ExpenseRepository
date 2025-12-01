package com.example.ExpenseService.controller;
import com.example.expenseservice.dto.*;
import com.example.expenseservice.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/expenses")
@RequiredArgsConstructor
@Validated

public class ExpenseController {
	private final ExpenseService service;

    @PostMapping
    public ResponseEntity<ExpenseDto> create(@Valid @RequestBody CreateExpenseDto dto) {
        return ResponseEntity.ok(service.createExpense(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseDto> update(@PathVariable UUID id, @Valid @RequestBody UpdateExpenseDto dto) {
        if (!id.equals(dto.getId())) throw new IllegalArgumentException("ID mismatch");
        return ResponseEntity.ok(service.updateExpense(dto));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<Void> submit(@PathVariable UUID id, @RequestParam UUID submitterId) {
        service.submitExpense(id, submitterId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseDto> get(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getExpense(id));
    }

    @GetMapping
    public ResponseEntity<List<ExpenseDto>> list(@RequestParam(required = false) UUID employeeId, @RequestParam(required = false) String status) {
        return ResponseEntity.ok(service.listExpenses(employeeId, status));
    }

    @PostMapping("/{id}/attachments")
    public ResponseEntity<ReceiptDto> upload(@PathVariable UUID id, @RequestParam("file") MultipartFile file) throws Exception {
        Path tmp = Files.createTempFile("upload", "tmp");
        file.transferTo(tmp.toFile());
        ReceiptDto r = service.uploadReceipt(id, tmp, file.getOriginalFilename(), file.getContentType(), file.getSize());
        Files.deleteIfExists(tmp);
        return ResponseEntity.ok(r);
    }

    @PostMapping("/{id}/duplicate-check")
    public ResponseEntity<?> duplicateCheck(@PathVariable UUID id) {
        ExpenseDto e = service.getExpense(id);
        DuplicateCheckRequest req = DuplicateCheckRequest.builder()
                .employeeId(e.getEmployeeId())
                .amount(e.getAmount())
                .date(e.getCreatedAt())
                .categoryId(e.getCategoryId())
                .build();
        boolean dup = service.duplicateCheck(req);
        return ResponseEntity.ok(dup);
    }

    @PostMapping("/{id}/finalize")
    public ResponseEntity<Void> finalize(@PathVariable UUID id, @RequestParam String payoutRef) {
        service.finalizeAndCreatePayout(id, payoutRef);
        return ResponseEntity.ok().build();
    }

}

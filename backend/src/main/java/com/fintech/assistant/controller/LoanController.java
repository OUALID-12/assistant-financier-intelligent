package com.fintech.assistant.controller;

import com.fintech.assistant.model.Loan;
import com.fintech.assistant.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Loans", description = "Loan management APIs")
public class LoanController {

    private final LoanService loanService;

    @PostMapping("/apply")
    @Operation(summary = "Apply for a new loan")
    public ResponseEntity<Loan> applyForLoan(@RequestBody Loan loan) {
        return ResponseEntity.ok(loanService.applyForLoan(loan));
    }

    @GetMapping("/eligibility")
    @Operation(summary = "Check loan eligibility")
    public ResponseEntity<Map<String, Object>> checkEligibility(
            @RequestParam Double amount,
            @RequestParam Integer termMonths) {
        return ResponseEntity.ok(loanService.checkEligibility(amount, termMonths));
    }

    @GetMapping
    @Operation(summary = "Get all loans for current user")
    public ResponseEntity<List<Loan>> getUserLoans() {
        return ResponseEntity.ok(loanService.getUserLoans());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get loan by ID")
    public ResponseEntity<Loan> getLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getLoanById(id));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update loan status (Admin only)")
    public ResponseEntity<Loan> updateLoanStatus(
            @PathVariable Long id,
            @RequestParam Loan.LoanStatus status) {
        return ResponseEntity.ok(loanService.updateLoanStatus(id, status));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all loans (Admin only)")
    public ResponseEntity<List<Loan>> getAllLoans() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get loans by status (Admin only)")
    public ResponseEntity<List<Loan>> getLoansByStatus(@PathVariable Loan.LoanStatus status) {
        return ResponseEntity.ok(loanService.getLoansByStatus(status));
    }
}

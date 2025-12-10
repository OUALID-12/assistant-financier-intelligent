package com.fintech.assistant.service;

import com.fintech.assistant.model.Loan;
import com.fintech.assistant.model.User;
import com.fintech.assistant.repository.LoanRepository;
import com.fintech.assistant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanService {

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;

    @Transactional
    public Loan applyForLoan(Loan loan) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        loan.setUser(user);
        loan.setStatus(Loan.LoanStatus.PENDING);

        // Calculate eligibility score
        double eligibilityScore = calculateEligibilityScore(user, loan);
        loan.setEligibilityScore(eligibilityScore);

        // Generate risk assessment
        String riskAssessment = generateRiskAssessment(user, loan, eligibilityScore);
        loan.setRiskAssessment(riskAssessment);

        // Calculate monthly payment if approved
        if (eligibilityScore >= 60.0) {
            double monthlyPayment = calculateMonthlyPayment(
                    loan.getRequestedAmount(),
                    loan.getInterestRate() != null ? loan.getInterestRate() : 5.0,
                    loan.getLoanTermMonths() != null ? loan.getLoanTermMonths() : 12);
            loan.setMonthlyPayment(monthlyPayment);
        }

        Loan savedLoan = loanRepository.save(loan);
        log.info("Loan application created for user {}: {} - Score: {}",
                username, loan.getRequestedAmount(), eligibilityScore);

        return savedLoan;
    }

    public Map<String, Object> checkEligibility(Double requestedAmount, Integer loanTermMonths) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> eligibility = new HashMap<>();

        // Create temporary loan for calculation
        Loan tempLoan = Loan.builder()
                .requestedAmount(requestedAmount)
                .loanTermMonths(loanTermMonths)
                .build();

        double score = calculateEligibilityScore(user, tempLoan);
        eligibility.put("eligibilityScore", score);
        eligibility.put("isEligible", score >= 60.0);

        double interestRate = calculateInterestRate(score);
        eligibility.put("recommendedInterestRate", interestRate);

        double monthlyPayment = calculateMonthlyPayment(requestedAmount, interestRate, loanTermMonths);
        eligibility.put("estimatedMonthlyPayment", monthlyPayment);

        eligibility.put("riskLevel", score >= 80 ? "LOW" : score >= 60 ? "MEDIUM" : "HIGH");
        eligibility.put("recommendations", generateRecommendations(user, score));

        return eligibility;
    }

    private double calculateEligibilityScore(User user, Loan loan) {
        double score = 50.0; // Base score

        // Income factor (30 points)
        if (user.getMonthlyIncome() != null && loan.getRequestedAmount() != null) {
            double incomeToLoanRatio = user.getMonthlyIncome() / loan.getRequestedAmount();
            if (incomeToLoanRatio >= 0.5)
                score += 30;
            else if (incomeToLoanRatio >= 0.3)
                score += 20;
            else if (incomeToLoanRatio >= 0.2)
                score += 10;
        }

        // Savings factor (20 points)
        if (user.getSavingsGoal() != null && user.getSavingsGoal() > 0) {
            score += 20;
        }

        // Account age factor (10 points)
        if (user.getCreatedAt() != null) {
            long monthsSinceCreation = java.time.temporal.ChronoUnit.MONTHS.between(
                    user.getCreatedAt(), LocalDateTime.now());
            if (monthsSinceCreation >= 6)
                score += 10;
            else if (monthsSinceCreation >= 3)
                score += 5;
        }

        // Loan amount factor (10 points)
        if (loan.getRequestedAmount() != null) {
            if (loan.getRequestedAmount() <= 5000)
                score += 10;
            else if (loan.getRequestedAmount() <= 10000)
                score += 5;
        }

        return Math.min(score, 100.0);
    }

    private String generateRiskAssessment(User user, Loan loan, double eligibilityScore) {
        StringBuilder assessment = new StringBuilder();

        if (eligibilityScore >= 80) {
            assessment.append("LOW RISK: Excellent candidate for loan approval. ");
        } else if (eligibilityScore >= 60) {
            assessment.append("MEDIUM RISK: Acceptable candidate with some conditions. ");
        } else {
            assessment.append("HIGH RISK: Additional verification required. ");
        }

        if (user.getMonthlyIncome() != null && loan.getRequestedAmount() != null) {
            double ratio = user.getMonthlyIncome() / loan.getRequestedAmount();
            assessment.append(String.format("Income-to-loan ratio: %.2f. ", ratio));
        }

        assessment.append("Purpose: ").append(loan.getLoanPurpose()).append(".");

        return assessment.toString();
    }

    private double calculateInterestRate(double eligibilityScore) {
        if (eligibilityScore >= 80)
            return 3.5;
        else if (eligibilityScore >= 70)
            return 4.5;
        else if (eligibilityScore >= 60)
            return 5.5;
        else
            return 7.0;
    }

    private double calculateMonthlyPayment(Double principal, Double annualRate, Integer months) {
        if (principal == null || annualRate == null || months == null || months == 0) {
            return 0.0;
        }

        double monthlyRate = annualRate / 100 / 12;
        if (monthlyRate == 0) {
            return principal / months;
        }

        double payment = principal * (monthlyRate * Math.pow(1 + monthlyRate, months)) /
                (Math.pow(1 + monthlyRate, months) - 1);

        return Math.round(payment * 100.0) / 100.0;
    }

    private List<String> generateRecommendations(User user, double score) {
        List<String> recommendations = new java.util.ArrayList<>();

        if (score < 60) {
            recommendations.add("Build your savings before applying for a loan");
            recommendations.add("Consider a smaller loan amount");
        }

        if (user.getMonthlyIncome() == null || user.getMonthlyIncome() == 0) {
            recommendations.add("Update your income information for better assessment");
        }

        if (score >= 60 && score < 80) {
            recommendations.add("Your application is likely to be approved with standard terms");
        }

        if (score >= 80) {
            recommendations.add("Excellent! You qualify for our best interest rates");
        }

        return recommendations;
    }

    public List<Loan> getUserLoans() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return loanRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Loan getLoanById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Loan not found"));
    }

    @Transactional
    public Loan updateLoanStatus(Long id, Loan.LoanStatus status) {
        Loan loan = getLoanById(id);
        loan.setStatus(status);

        if (status == Loan.LoanStatus.APPROVED) {
            loan.setApprovedAt(LocalDateTime.now());
            loan.setApprovedAmount(loan.getRequestedAmount());
        }

        return loanRepository.save(loan);
    }

    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    public List<Loan> getLoansByStatus(Loan.LoanStatus status) {
        return loanRepository.findByStatus(status);
    }
}

package com.fintech.assistant.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "loans")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "requested_amount", nullable = false)
    private Double requestedAmount;

    @Column(name = "approved_amount")
    private Double approvedAmount;

    @Column(name = "interest_rate")
    private Double interestRate;

    @Column(name = "loan_term_months")
    private Integer loanTermMonths;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoanStatus status = LoanStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "loan_purpose")
    private LoanPurpose loanPurpose;

    @Column(name = "eligibility_score")
    private Double eligibilityScore;

    @Column(name = "risk_assessment", length = 1000)
    private String riskAssessment;

    @Column(name = "monthly_payment")
    private Double monthlyPayment;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    public enum LoanStatus {
        PENDING, APPROVED, REJECTED, DISBURSED, COMPLETED
    }

    public enum LoanPurpose {
        AGRICULTURE, BUSINESS, EDUCATION, HEALTHCARE,
        HOME_IMPROVEMENT, EMERGENCY, OTHER
    }
}

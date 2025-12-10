package com.fintech.assistant.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Column(length = 500)
    private String description;

    @Column(name = "merchant_name")
    private String merchantName;

    @CreatedDate
    @Column(name = "transaction_date", nullable = false, updatable = false)
    private LocalDateTime transactionDate;

    @Column(name = "balance_after")
    private Double balanceAfter;

    public enum TransactionType {
        INCOME, EXPENSE, SAVINGS, LOAN_PAYMENT
    }

    public enum Category {
        // Income categories
        SALARY, BUSINESS, AGRICULTURE, OTHER_INCOME,

        // Expense categories
        FOOD, TRANSPORT, HEALTHCARE, EDUCATION,
        UTILITIES, ENTERTAINMENT, CLOTHING, OTHER_EXPENSE,

        // Savings & Loans
        SAVINGS, LOAN, INVESTMENT
    }
}

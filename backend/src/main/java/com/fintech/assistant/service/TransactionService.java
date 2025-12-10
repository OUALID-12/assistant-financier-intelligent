package com.fintech.assistant.service;

import com.fintech.assistant.model.Transaction;
import com.fintech.assistant.model.User;
import com.fintech.assistant.repository.TransactionRepository;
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
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public Transaction createTransaction(Transaction transaction) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        transaction.setUser(user);
        Transaction savedTransaction = transactionRepository.save(transaction);

        log.info("Transaction created for user {}: {} - {}", username, transaction.getType(), transaction.getAmount());
        return savedTransaction;
    }

    public List<Transaction> getUserTransactions() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return transactionRepository.findByUserOrderByTransactionDateDesc(user);
    }

    public List<Transaction> getTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return transactionRepository.findByUserAndTransactionDateBetween(user, startDate, endDate);
    }

    public Map<String, Object> getTransactionStatistics() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> stats = new HashMap<>();

        // Calculate total income
        Double totalIncome = transactionRepository.sumAmountByUserAndType(user, Transaction.TransactionType.INCOME);
        stats.put("totalIncome", totalIncome != null ? totalIncome : 0.0);

        // Calculate total expenses
        Double totalExpenses = transactionRepository.sumAmountByUserAndType(user, Transaction.TransactionType.EXPENSE);
        stats.put("totalExpenses", totalExpenses != null ? totalExpenses : 0.0);

        // Calculate total savings
        Double totalSavings = transactionRepository.sumAmountByUserAndType(user, Transaction.TransactionType.SAVINGS);
        stats.put("totalSavings", totalSavings != null ? totalSavings : 0.0);

        // Calculate balance
        double balance = (totalIncome != null ? totalIncome : 0.0) -
                (totalExpenses != null ? totalExpenses : 0.0);
        stats.put("currentBalance", balance);

        // Get recent transactions
        List<Transaction> recent = transactionRepository.findRecentTransactionsByUser(user);
        stats.put("recentTransactions", recent.stream().limit(5).toList());

        // Transaction count
        stats.put("totalTransactions", transactionRepository.findByUserOrderByTransactionDateDesc(user).size());

        return stats;
    }

    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
    }

    @Transactional
    public void deleteTransaction(Long id) {
        Transaction transaction = getTransactionById(id);

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!transaction.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Unauthorized to delete this transaction");
        }

        transactionRepository.delete(transaction);
        log.info("Transaction deleted: {}", id);
    }
}

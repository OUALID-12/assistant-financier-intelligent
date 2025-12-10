package com.fintech.assistant.repository;

import com.fintech.assistant.model.Loan;
import com.fintech.assistant.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByUserOrderByCreatedAtDesc(User user);

    List<Loan> findByStatus(Loan.LoanStatus status);

    List<Loan> findByUserAndStatus(User user, Loan.LoanStatus status);
}
